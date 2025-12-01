package za.co.nedbank.pervasive_service.service;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AutomativeService {

    private final Driver driver;

    public AutomativeService(Driver driver){
        this.driver =driver;
    }

    /**
     * 1. Aggregate SUM of cars manufactured per Car Make
     * Returns e.g. [{make: "Toyota", count: 120}, {make: "Ford", count: 95}, ...]
     */
    public List<Map<String, Object>> getCountTrendPerCarMake() {
        String cypher = """
            MATCH (c:Car)-[:HAS_MAKE]->(m:Make)
            RETURN m.name AS make, COUNT(c) AS count
            ORDER BY count DESC
        """;

        try (Session session = driver.session()) {
            return session.run(cypher)
                    .list(record -> Map.of(
                            "make", record.get("make").asString(),
                            "count", record.get("count").asLong()
                    ));
        }
    }

    /**
     * 2. Aggregate SUM of cars manufactured per Year–Model
     * Returns e.g. [{year: 2020, model: "Hilux", count: 40}]
     */
    public List<Map<String, Object>> getCountTrendPerYearModel() {
        String cypher = """
            MATCH (c:Car)
            RETURN c.year AS year, c.model AS model, COUNT(c) AS count
            ORDER BY year ASC, count DESC
        """;

        try (Session session = driver.session()) {
            return session.run(cypher)
                    .list(record -> Map.of(
                            "year", record.get("year").asInt(),
                            "model", record.get("model").asString(),
                            "count", record.get("count").asLong()
                    ));
        }
    }

    /**
     * 3. Average Yearly Production Rate
     * Average = count(cars of Make per year) / total cars for that year
     * Returns e.g.:
     * [
     *   {year: 2020, averageProductionRate: 0.25},
     *   {year: 2021, averageProductionRate: 0.33}
     * ]
     */
    public List<Map<String, Object>> getAverageYearlyProductionRate() {
        String cypher = """
            // Count total vehicles per year
            MATCH (c:Car)
            WITH c.year AS year, COUNT(c) AS total
            ORDER BY year
            WITH year, total

            // Count per make per year
            MATCH (c2:Car)
            WITH year, total, c2
            WHERE c2.year = year
            MATCH (c2)-[:HAS_MAKE]->(m:Make)
            WITH year, total, m.name AS make, COUNT(c2) AS makeCount

            // Compute ratio per make
            WITH year, total, makeCount * 1.0 / total AS ratio

            // Final average across all makes
            RETURN year, AVG(ratio) AS averageProductionRate
            ORDER BY year ASC
        """;

        try (Session session = driver.session()) {
            return session.run(cypher)
                    .list(record -> Map.of(
                            "year", record.get("year").asInt(),
                            "averageProductionRate", record.get("averageProductionRate").asDouble()
                    ));
        }
    }
}
