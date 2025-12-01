package za.co.nedbank.pervasive_service.service;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.neo4j.driver.Transaction;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

@Service
public class CarImportService {

    private final Driver driver;

    public CarImportService(Driver driver) {
        this.driver = driver;
    }

    public void loadCsvToNeo4j(InputStream inputStream) throws Exception {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream));
             Session session = driver.session();
             Transaction tx = session.beginTransaction()) {

            String line;
            boolean header = true;

            while ((line = br.readLine()) != null) {

                if (header) {
                    header = false;
                    continue;
                }

                String[] row = line.split(",");

                Map<String, Object> params = new HashMap<>();
                params.put("year", Integer.parseInt(row[0]));
                params.put("model", row[1]);
                params.put("color", row[2]);
                params.put("shape", row[3]);
                params.put("make", row[4]);
                params.put("transmission", row[5]);
                params.put("fuel", row[6]);

                tx.run("""
                        MERGE (c:Car {year: $year, model: $model})
                        MERGE (make:Make {name: $make})
                        MERGE (model:Model {name: $model})
                        MERGE (color:Color {name: $color})
                        MERGE (shape:Shape {name: $shape})
                        MERGE (trans:Transmission {type: $transmission})
                        MERGE (fuel:Fuel {type: $fuel})

                        MERGE (c)-[:HAS_MAKE]->(make)
                        MERGE (c)-[:HAS_MODEL]->(model)
                        MERGE (c)-[:HAS_COLOR]->(color)
                        MERGE (c)-[:HAS_SHAPE]->(shape)
                        MERGE (c)-[:HAS_TRANSMISSION]->(trans)
                        MERGE (c)-[:HAS_FUEL]->(fuel)
                    """, params);
            }

            tx.commit();
        }
    }
}

