package sk.upjs.ics.service;

import org.junit.jupiter.api.Test;
import sk.upjs.ics.dao.AbstractDaoTest;
import sk.upjs.ics.entity.Algorithm;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.entity.Challenge;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CatalogServiceTest extends AbstractDaoTest {

    private final CatalogService catalog = new CatalogService(algorithmDao, challengeDao);

    @Test
    void emptyDatabaseGivesEmptyMaps() {
        assertTrue(catalog.algorithmsById().isEmpty());
        assertTrue(catalog.challengesById().isEmpty());
    }

    @Test
    void mapsAreKeyedById() {
        Algorithm a = newAlgorithm("Caesar", AlgorithmType.SUBSTITUTION);
        Algorithm b = newAlgorithm("Atbash", AlgorithmType.SUBSTITUTION);
        Challenge c = newChallenge(a, 2, 20);

        Map<Long, Algorithm> algorithms = catalog.algorithmsById();
        assertEquals(a, algorithms.get(a.id()));
        assertEquals(b, algorithms.get(b.id()));
        assertEquals(List.of(b.id(), a.id()), List.copyOf(algorithms.keySet()));    // the order of findAll (by name)
        assertEquals(c, catalog.challengesById().get(c.id()));
        assertNull(catalog.challengesById().get(999L));
    }
}
