package sk.upjs.ics.service;

import sk.upjs.ics.dao.AlgorithmDao;
import sk.upjs.ics.dao.ChallengeDao;
import sk.upjs.ics.dao.DaoFactory;
import sk.upjs.ics.entity.Algorithm;
import sk.upjs.ics.entity.Challenge;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Challenge, Lesson and Attempt keep only the ID of their algorithm/challenge. The UI needs names and difficulty,
 * so it asks this service for id -> entity maps (built from findAll(); the data set is small).
 */
public class CatalogService {

    private final AlgorithmDao algorithmDao;
    private final ChallengeDao challengeDao;

    public CatalogService(AlgorithmDao algorithmDao, ChallengeDao challengeDao) {
        this.algorithmDao = algorithmDao;
        this.challengeDao = challengeDao;
    }

    public static CatalogService create() {
        return new CatalogService(DaoFactory.INSTANCE.getAlgorithmDao(), DaoFactory.INSTANCE.getChallengeDao());
    }

    public Map<Long, Algorithm> algorithmsById() {
        Map<Long, Algorithm> map = new LinkedHashMap<>();
        for (Algorithm a : algorithmDao.findAll()) {
            map.put(a.id(), a);
        }
        return map;
    }

    public Map<Long, Challenge> challengesById() {
        Map<Long, Challenge> map = new LinkedHashMap<>();
        for (Challenge c : challengeDao.findAll()) {
            map.put(c.id(), c);
        }
        return map;
    }
}
