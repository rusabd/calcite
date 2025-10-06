package com.smooth;

import org.apache.calcite.schema.Schema;
import org.apache.calcite.schema.SchemaFactory;
import org.apache.calcite.schema.SchemaPlus;
import org.apache.calcite.schema.Table;
import org.apache.calcite.schema.impl.AbstractSchema;
import org.apache.calcite.schema.impl.AbstractTable;
import org.apache.calcite.rel.type.RelDataType;
import org.apache.calcite.rel.type.RelDataTypeFactory;
import org.apache.calcite.sql.type.SqlTypeName;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class SampleDataSchema {


    private SampleDataSchema() {
        throw new IllegalStateException("Utility class");
    }

    private static final Logger logger = LoggerFactory.getLogger(SampleDataSchema.class);

    public static class Factory implements SchemaFactory {
        @Override
        public Schema create(SchemaPlus parentSchema, String name, Map<String, Object> operand) {
            logger.info("Creating sample data schema: {}", name);
            return new SampleSchema();
        }
    }

    public static class SampleSchema extends AbstractSchema {

        private final Map<String, Table> tableMap;

        public SampleSchema() {
            this.tableMap = new HashMap<>();
            initializeTables();
        }

        @Override
        protected Map<String, Table> getTableMap() {
            return tableMap;
        }

        private void initializeTables() {
            // Users table
            tableMap.put("users", new SampleTable(
                    "users",
                    new String[] { "id", "name", "email", "age", "active", "department_id", "created_date" },
                    new SqlTypeName[] { SqlTypeName.INTEGER, SqlTypeName.VARCHAR, SqlTypeName.VARCHAR,
                            SqlTypeName.INTEGER, SqlTypeName.BOOLEAN, SqlTypeName.INTEGER, SqlTypeName.DATE }));

            // Posts table
            tableMap.put("posts", new SampleTable(
                    "posts",
                    new String[] { "id", "user_id", "title", "content", "created_date", "updated_date" },
                    new SqlTypeName[] { SqlTypeName.INTEGER, SqlTypeName.INTEGER, SqlTypeName.VARCHAR,
                            SqlTypeName.VARCHAR, SqlTypeName.DATE, SqlTypeName.DATE }));

            // Employees table
            tableMap.put("employees", new SampleTable(
                    "employees",
                    new String[] { "id", "name", "department", "salary", "hire_date", "manager_id" },
                    new SqlTypeName[] { SqlTypeName.INTEGER, SqlTypeName.VARCHAR, SqlTypeName.VARCHAR,
                            SqlTypeName.DECIMAL, SqlTypeName.DATE, SqlTypeName.INTEGER }));

            // Departments table
            tableMap.put("departments", new SampleTable(
                    "departments",
                    new String[] { "id", "name", "budget", "location" },
                    new SqlTypeName[] { SqlTypeName.INTEGER, SqlTypeName.VARCHAR, SqlTypeName.DECIMAL,
                            SqlTypeName.VARCHAR }));

            // Orders table
            tableMap.put("orders", new SampleTable(
                    "orders",
                    new String[] { "id", "customer_id", "product_id", "quantity", "order_date", "total_amount" },
                    new SqlTypeName[] { SqlTypeName.INTEGER, SqlTypeName.INTEGER, SqlTypeName.INTEGER,
                            SqlTypeName.INTEGER, SqlTypeName.DATE, SqlTypeName.DECIMAL }));

            // Products table
            tableMap.put("products", new SampleTable(
                    "products",
                    new String[] { "id", "name", "category", "price", "stock_quantity", "supplier_id" },
                    new SqlTypeName[] { SqlTypeName.INTEGER, SqlTypeName.VARCHAR, SqlTypeName.VARCHAR,
                            SqlTypeName.DECIMAL, SqlTypeName.INTEGER, SqlTypeName.INTEGER }));

            logger.info("Initialized {} sample tables", tableMap.size());
        }
    }

    /**
     * Sample table implementation
     */
    public static class SampleTable extends AbstractTable {

        private final String tableName;
        private final String[] columnNames;
        private final SqlTypeName[] columnTypes;

        public SampleTable(String tableName, String[] columnNames, SqlTypeName[] columnTypes) {
            this.tableName = tableName;
            this.columnNames = columnNames;
            this.columnTypes = columnTypes;
        }

        @Override
        public RelDataType getRowType(RelDataTypeFactory typeFactory) {
            RelDataTypeFactory.Builder builder = typeFactory.builder();

            for (int i = 0; i < columnNames.length; i++) {
                builder.add(columnNames[i], columnTypes[i]);
            }

            return builder.build();
        }

        public String getTableName() {
            return tableName;
        }

        public String[] getColumnNames() {
            return columnNames;
        }

        public SqlTypeName[] getColumnTypes() {
            return columnTypes;
        }

        /**
         * Generate sample SQL statements for this table
         */
        public String[] generateSampleQueries() {
            return new String[] {
                    // Basic SELECT
                    String.format("SELECT * FROM %s", tableName),

                    // SELECT with specific columns
                    String.format("SELECT %s FROM %s", String.join(", ", columnNames), tableName),

                    // SELECT with WHERE clause
                    String.format("SELECT * FROM %s WHERE %s = 1", tableName, columnNames[0]),

                    // SELECT with ORDER BY
                    String.format("SELECT * FROM %s ORDER BY %s", tableName, columnNames[0]),

                    // COUNT query
                    String.format("SELECT COUNT(*) FROM %s", tableName)
            };
        }
    }

    /**
     * Utility class to generate sample SQL statements
     */
    public static class SampleQueryGenerator {

        private static final Logger logger = LoggerFactory.getLogger(SampleQueryGenerator.class);

        /**
         * Generate sample SQL statements for testing
         */
        public static String[] generateSampleQueries() {
            return new String[] {
                    // Basic queries
                    "SELECT * FROM users",
                    "SELECT id, name, email FROM users WHERE age > 25",
                    "SELECT COUNT(*) FROM users WHERE active = true",

                    // JOIN queries
                    "SELECT u.name, p.title FROM users u JOIN posts p ON u.id = p.user_id",
                    "SELECT e.name, d.name as department FROM employees e JOIN departments d ON e.department = d.name",

                    // Aggregation queries
                    "SELECT department, COUNT(*), AVG(salary) FROM employees GROUP BY department",
                    "SELECT category, SUM(stock_quantity) FROM products GROUP BY category",

                    // Subqueries
                    "SELECT * FROM users WHERE id IN (SELECT user_id FROM posts WHERE created_date > '2024-01-01')",
                    "SELECT * FROM employees WHERE salary > (SELECT AVG(salary) FROM employees)",

                    // Complex queries
                    """
                            SELECT u.name, COUNT(p.id) as post_count
                            FROM users u
                            LEFT JOIN posts p ON u.id = p.user_id
                            WHERE u.active = true
                            GROUP BY u.id, u.name
                            HAVING COUNT(p.id) > 0
                            ORDER BY post_count DESC
                            """,

                    // Window functions
                    "SELECT name, salary, ROW_NUMBER() OVER (PARTITION BY department ORDER BY salary DESC) as rank FROM employees",

                    // CTE
                    """
                            WITH top_earners AS (
                                SELECT * FROM employees WHERE salary > 100000
                            )
                            SELECT * FROM top_earners ORDER BY salary DESC
                            """
            };
        }

        /**
         * Generate sample DDL statements
         */
        public static String[] generateSampleDDL() {
            return new String[] {
                    "CREATE TABLE users (id INT PRIMARY KEY, name VARCHAR(100), email VARCHAR(255))",
                    "CREATE TABLE posts (id INT PRIMARY KEY, user_id INT, title VARCHAR(200), content TEXT)",
                    "CREATE INDEX idx_users_email ON users(email)",
                    "CREATE INDEX idx_posts_user_id ON posts(user_id)",
                    "ALTER TABLE users ADD COLUMN age INT",
                    "CREATE VIEW active_users AS SELECT * FROM users WHERE active = true",
                    "DROP TABLE IF EXISTS old_table"
            };
        }

        /**
         * Generate sample DML statements
         */
        public static String[] generateSampleDML() {
            return new String[] {
                    "INSERT INTO users (name, email) VALUES ('John Doe', 'john@example.com')",
                    "INSERT INTO posts (user_id, title, content) VALUES (1, 'Hello World', 'My first post')",
                    "UPDATE users SET email = 'newemail@example.com' WHERE id = 1",
                    "UPDATE posts SET title = 'Updated Title' WHERE id = 1",
                    "DELETE FROM posts WHERE created_date < '2023-01-01'",
                    "DELETE FROM users WHERE active = false"
            };
        }

        /**
         * Print all sample queries to console
         */
        public static void printSampleQueries() {
            logger.info("=== Sample SQL Queries ===");

            String[] queries = generateSampleQueries();
            for (int i = 0; i < queries.length; i++) {
                logger.info("Query {}: {}", i + 1, queries[i]);
            }

            logger.info("\n=== Sample DDL Statements ===");
            String[] ddlStatements = generateSampleDDL();
            for (int i = 0; i < ddlStatements.length; i++) {
                logger.info("DDL {}: {}", i + 1, ddlStatements[i]);
            }

            logger.info("\n=== Sample DML Statements ===");
            String[] dmlStatements = generateSampleDML();
            for (int i = 0; i < dmlStatements.length; i++) {
                logger.info("DML {}: {}", i + 1, dmlStatements[i]);
            }
        }
    }
}
