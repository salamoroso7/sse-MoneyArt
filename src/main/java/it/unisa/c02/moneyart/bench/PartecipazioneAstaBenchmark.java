package it.unisa.c02.moneyart.bench;

import it.unisa.c02.moneyart.gestione.vendite.aste.service.AstaServiceImpl;
import it.unisa.c02.moneyart.model.beans.Asta;
import it.unisa.c02.moneyart.model.dao.AstaDaoImpl;
import it.unisa.c02.moneyart.model.dto.AuctionOfferResult;
import it.unisa.c02.moneyart.utils.locking.AstaLockingSingleton;
import java.math.BigDecimal;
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

@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 300, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 10, time = 400, timeUnit = TimeUnit.MILLISECONDS)
@Fork(2)
public class PartecipazioneAstaBenchmark {

    private AstaServiceImpl astaService;
    private Asta activeAsta;
    private BigDecimal offer;

    @Setup(Level.Trial)
    public void setupTrial() {
        this.activeAsta = new Asta();
        this.activeAsta.setId(100);

        AstaDaoImpl aDao = new AstaDaoImpl(null) {
            @Override
            public AuctionOfferResult doPlaceOffer(int auctionId, int userId, BigDecimal amount) {
                return AuctionOfferResult.ACCEPTED;
            }
        };

        this.astaService = new AstaServiceImpl(
                aDao, null, null, null, null, AstaLockingSingleton.retrieveIstance(), null);
        this.offer = BigDecimal.valueOf(1001L);
    }

    @Benchmark
    @Threads(1)
    // Measures service and lock overhead with an in-memory DAO, not JDBC transaction cost.
    public void benchmark_placeOffer_singleThread(Blackhole bh) {
        bh.consume(astaService.placeOffer(activeAsta.getId(), 2, offer));
    }

    @Benchmark
    @Threads(8)
    public void benchmark_placeOffer_contended8Threads(Blackhole bh) {
        bh.consume(astaService.placeOffer(activeAsta.getId(), 2, offer));
    }
}