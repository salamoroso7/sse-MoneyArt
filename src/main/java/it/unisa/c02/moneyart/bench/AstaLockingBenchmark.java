package it.unisa.c02.moneyart.bench;

import it.unisa.c02.moneyart.model.beans.Asta;
import it.unisa.c02.moneyart.model.beans.Opera;
import it.unisa.c02.moneyart.utils.locking.AstaLockingSingleton;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;
import org.openjdk.jmh.infra.ThreadParams;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 300, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 10, time = 400, timeUnit = TimeUnit.MILLISECONDS)
@Fork(2)
public class AstaLockingBenchmark {

    @Param({"10", "100", "1000"})
    private int distinctAuctions;

    private AstaLockingSingleton lockingSingleton;
    private Asta[] aste;

    @Setup(Level.Trial)
    public void setup() {
        this.lockingSingleton = AstaLockingSingleton.retrieveIstance();
        this.aste = new Asta[distinctAuctions];
        for (int i = 0; i < distinctAuctions; i++) {
            Opera op = new Opera();
            op.setId(i + 1);
            Asta a = new Asta(op, new Date(), new Date(System.currentTimeMillis() + 3600_000L), Asta.Stato.IN_CORSO);
            a.setId(i + 1);
            aste[i] = a;
        }
    }

    @Benchmark
    public void baseline_lockAndUnlock(Blackhole bh, ThreadParams threadParams) {
        int targetIndex = threadParams.getThreadIndex() % distinctAuctions;
        Asta target = aste[targetIndex];
        lockingSingleton.lockAsta(target);
        try {
            bh.consume(target);
        } finally {
            lockingSingleton.unlockAsta(target);
        }
    }

    @Benchmark
    public void benchmark_lockAndUnlockUser(Blackhole bh, ThreadParams threadParams) {
        int userId = threadParams.getThreadIndex() % distinctAuctions + 1;
        lockingSingleton.lockUser(userId);
        try {
            bh.consume(userId);
        } finally {
            lockingSingleton.unlockUser(userId);
        }
    }

    @Benchmark
    @Threads(8)
    public void benchmark_lockAndUnlockUserContended(Blackhole bh) {
        lockingSingleton.lockUser(1);
        try {
            bh.consume(1);
        } finally {
            lockingSingleton.unlockUser(1);
        }
    }

    @Benchmark
    public void benchmark_lockUserAndAuction(Blackhole bh, ThreadParams threadParams) {
        int targetIndex = threadParams.getThreadIndex() % distinctAuctions;
        int userId = targetIndex + 1;
        Asta target = aste[targetIndex];
        lockingSingleton.lockUser(userId);
        try {
            lockingSingleton.lockAsta(target);
            try {
                bh.consume(target);
            } finally {
                lockingSingleton.unlockAsta(target);
            }
        } finally {
            lockingSingleton.unlockUser(userId);
        }
    }

    @Benchmark
    @Threads(8)
    public void benchmark_lockUserAndAuctionContended(Blackhole bh) {
        Asta target = aste[0];
        lockingSingleton.lockUser(1);
        try {
            lockingSingleton.lockAsta(target);
            try {
                bh.consume(target);
            } finally {
                lockingSingleton.unlockAsta(target);
            }
        } finally {
            lockingSingleton.unlockUser(1);
        }
    }
}