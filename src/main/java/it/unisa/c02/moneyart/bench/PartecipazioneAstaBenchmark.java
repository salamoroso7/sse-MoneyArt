package it.unisa.c02.moneyart.bench;

import it.unisa.c02.moneyart.gestione.vendite.aste.service.AstaServiceImpl;
import it.unisa.c02.moneyart.model.beans.Asta;
import it.unisa.c02.moneyart.model.beans.Notifica;
import it.unisa.c02.moneyart.model.beans.Opera;
import it.unisa.c02.moneyart.model.beans.Partecipazione;
import it.unisa.c02.moneyart.model.beans.Utente;
import it.unisa.c02.moneyart.model.dao.AstaDaoImpl;
import it.unisa.c02.moneyart.model.dao.NotificaDaoImpl;
import it.unisa.c02.moneyart.model.dao.OperaDaoImpl;
import it.unisa.c02.moneyart.model.dao.PartecipazioneDaoImpl;
import it.unisa.c02.moneyart.model.dao.UtenteDaoImpl;
import it.unisa.c02.moneyart.utils.locking.AstaLockingSingleton;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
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

    @Param({"1", "50", "200"})
    private int existingBidsCount;

    private AstaServiceImpl astaService;
    private Utente bidder;
    private Utente artist;
    private Opera opera;
    private Asta activeAsta;
    private List<Partecipazione> basePartecipazioni;
    private AtomicLong nextOffer;

    @Setup(Level.Trial)
    public void setupTrial() {
        this.artist = new Utente("Artista", "Test", null, "artist@test.it",
                "artist1", null, new byte[]{1, 2, 3}, 1000.0);
        this.artist.setId(1);

        this.bidder = new Utente("Offerente", "Test", null, "bidder@test.it",
                "bidder1", null, new byte[]{4, 5, 6}, 1_000_000_000.0);
        this.bidder.setId(2);

        this.opera = new Opera("OperaAsta", "Descrizione", Opera.Stato.ALL_ASTA,
                null, artist, artist, "certificato");
        this.opera.setId(10);

        this.activeAsta = new Asta(opera, new Date(System.currentTimeMillis() - 60_000L),
                new Date(System.currentTimeMillis() + 3_600_000L), Asta.Stato.IN_CORSO);
        this.activeAsta.setId(100);

        this.basePartecipazioni = new ArrayList<>(existingBidsCount);
        for (int i = 1; i <= existingBidsCount; i++) {
            Partecipazione p = new Partecipazione(activeAsta, artist, 10.0 + i);
            p.setId(i);
            basePartecipazioni.add(p);
        }

        UtenteDaoImpl uDao = new UtenteDaoImpl(null) {
            @Override
            public Utente doRetrieveById(int id) {
                return (id == bidder.getId()) ? bidder : artist;
            }

            @Override
            public void doUpdate(Utente item) {
                // No-op in memoria per isolare la CPU dal DB
            }

            @Override
            public List<Utente> doRetrieveFollowersByUserId(int id) {
                return Collections.singletonList(artist);
            }
        };

        OperaDaoImpl oDao = new OperaDaoImpl(null) {
            @Override
            public Opera doRetrieveById(int id) {
                return opera;
            }

            @Override
            public void doUpdate(Opera item) {
                // No-op in memoria
            }
        };

        AstaDaoImpl aDao = new AstaDaoImpl(null) {
            @Override
            public Asta doRetrieveById(int id) {
                return activeAsta;
            }

            @Override
            public void doUpdate(Asta item) {
                // No-op in memoria
            }
        };

        PartecipazioneDaoImpl pDao = new PartecipazioneDaoImpl(null) {
            @Override
            public boolean doCreate(Partecipazione item) {
                return true;
            }

            @Override
            public List<Partecipazione> doRetrieveAllByAuctionId(int id) {
                return activeAsta.getPartecipazioni();
            }
        };

        NotificaDaoImpl nDao = new NotificaDaoImpl(null) {
            @Override
            public boolean doCreate(Notifica item) {
                return true;
            }
        };

        this.astaService = new AstaServiceImpl(
                aDao, oDao, uDao, pDao, null, AstaLockingSingleton.retrieveIstance(), nDao);
    }

    @Setup(Level.Iteration)
    public void setupIteration() {
        this.bidder.setSaldo(1_000_000_000.0);
        this.activeAsta.setPartecipazioni(new ArrayList<>(basePartecipazioni));
        this.nextOffer = new AtomicLong(1000L + existingBidsCount);
    }

    @Benchmark
    @Threads(1)
    public void baseline_partecipateAuction_singleThread(Blackhole bh) {
        double offer = nextOffer.incrementAndGet();
        bh.consume(astaService.partecipateAuction(bidder, activeAsta, offer));
    }

    @Benchmark
    @Threads(8)
    public void baseline_partecipateAuction_contended8Threads(Blackhole bh) {
        double offer = nextOffer.incrementAndGet();
        bh.consume(astaService.partecipateAuction(bidder, activeAsta, offer));
    }
}