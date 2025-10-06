package com.smooth;

import org.apache.calcite.avatica.util.Casing;
import org.apache.calcite.avatica.util.Quoting;
import org.apache.calcite.config.Lex;
import org.apache.calcite.plan.RelOptUtil;
import org.apache.calcite.plan.hep.HepPlanner;
import org.apache.calcite.plan.hep.HepProgram;
import org.apache.calcite.rel.RelNode;
import org.apache.calcite.rel.rules.FilterJoinRule;
import org.apache.calcite.rel.rules.FilterMergeRule;
import org.apache.calcite.rel.rules.FilterProjectTransposeRule;
import org.apache.calcite.rel.rules.FilterTableScanRule;
import org.apache.calcite.rel.rules.ProjectMergeRule;
import org.apache.calcite.rel.rules.ProjectTableScanRule;
import org.apache.calcite.schema.SchemaPlus;
import org.apache.calcite.sql.SqlDialect;
import org.apache.calcite.sql.SqlNode;
import org.apache.calcite.sql.SqlSelect;
import org.apache.calcite.sql.dialect.AnsiSqlDialect;
import org.apache.calcite.sql.parser.SqlParser;
import org.apache.calcite.sql.validate.SqlConformanceEnum;
import org.apache.calcite.tools.FrameworkConfig;
import org.apache.calcite.tools.Frameworks;
import org.apache.calcite.tools.Planner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Demo class showcasing Apache Calcite SQL parsing capabilities
 */
public class Demo {

    private static final Logger logger = LoggerFactory.getLogger(Demo.class);

    public static void main(String[] args) {
        logger.info("Starting Apache Calcite Parsing Demo");

        Demo demo = new Demo();

        // // Demo 1: Basic SQL Parsing
        // demo.basicSqlParsing();

        // // Demo 2: Complex Query Parsing
        // demo.complexQueryParsing();

        // // Demo 3: DDL Statement Parsing
        // demo.ddlStatementParsing();

        // // Demo 4: SQL Validation
        // demo.sqlValidation();

        // // Demo 5: SQL Dialect Conversion
        // demo.sqlDialectConversion();

        // Demo 6: SQL Query Optimization
        demo.sqlOptimization();

        logger.info("Demo completed successfully!");
    }

    /**
     * Demo 1: Basic SQL parsing with different types of statements
     */
    private void basicSqlParsing() {
        logger.info("\n=== Demo 1: Basic SQL Parsing ===");

        String[] sqlStatements = {
                "SELECT * FROM users",
                "SELECT id, name, email FROM users WHERE age > 25",
                "SELECT COUNT(*) FROM users",
                "INSERT INTO users (name, email) VALUES ('John', 'john@example.com')",
                "UPDATE users SET email = 'newemail@example.com' WHERE id = 1",
                "DELETE FROM users WHERE age < 18"
        };

        for (String sql : sqlStatements) {
            try {
                SqlParser parser = createSqlParser(sql);
                SqlNode sqlNode = parser.parseQuery();

                logger.info("SQL: {}", sql);
                logger.info("Parsed as: {}", sqlNode.getClass().getSimpleName());
                logger.info("SQL Kind: {}", sqlNode.getKind());
                logger.info("Unparsed: {}", sqlNode.toString());
                logger.info("---");

            } catch (Exception e) {
                logger.error("Error parsing SQL: {}", sql, e);
            }
        }
    }

    /**
     * Demo 2: Complex query parsing with joins, subqueries, and aggregations
     */
    private void complexQueryParsing() {
        logger.info("\n=== Demo 2: Complex Query Parsing ===");

        String[] complexQueries = {
                // JOIN query
                "SELECT u.name, p.title FROM users u JOIN posts p ON u.id = p.user_id",

                // Subquery
                "SELECT * FROM users WHERE id IN (SELECT user_id FROM posts WHERE created_date > '2024-01-01')",

                // Aggregation with GROUP BY
                "SELECT department, COUNT(*), AVG(salary) FROM employees GROUP BY department HAVING COUNT(*) > 5",

                // Window function
                "SELECT name, salary, ROW_NUMBER() OVER (PARTITION BY department ORDER BY salary DESC) as rank FROM employees",

                // CTE (Common Table Expression)
                "WITH top_earners AS (SELECT * FROM employees WHERE salary > 100000) SELECT * FROM top_earners"
        };

        for (String sql : complexQueries) {
            try {
                SqlParser parser = createSqlParser(sql);
                SqlNode sqlNode = parser.parseQuery();

                logger.info("Complex SQL: {}", sql);
                logger.info("Parsed successfully as: {}", sqlNode.getClass().getSimpleName());

                // Demonstrate accessing specific parts of the parsed tree
                if (sqlNode instanceof SqlSelect) {
                    SqlSelect select = (SqlSelect) sqlNode;
                    logger.info("  - Select list items: {}", select.getSelectList().size());
                    logger.info("  - From clause present: {}", select.getFrom() != null);
                    logger.info("  - Where clause present: {}", select.getWhere() != null);
                    logger.info("  - Group by present: {}", select.getGroup() != null);
                    logger.info("  - Having clause present: {}", select.getHaving() != null);
                    logger.info("  - Order by present: {}", select.getOrderList() != null);
                }

                logger.info("---");

            } catch (Exception e) {
                logger.error("Error parsing complex SQL: {}", sql, e);
            }
        }
    }

    /**
     * Demo 3: DDL statement parsing
     */
    private void ddlStatementParsing() {
        logger.info("\n=== Demo 3: DDL Statement Parsing ===");

        String[] ddlStatements = {
                "CREATE TABLE users (id INT PRIMARY KEY, name VARCHAR(100), email VARCHAR(255))",
                "CREATE INDEX idx_users_email ON users(email)",
                "ALTER TABLE users ADD COLUMN age INT",
                "DROP TABLE users",
                "CREATE VIEW active_users AS SELECT * FROM users WHERE active = true"
        };

        for (String sql : ddlStatements) {
            try {
                SqlParser parser = createSqlParser(sql);
                SqlNode sqlNode = parser.parseStmt();

                logger.info("DDL Statement: {}", sql);
                logger.info("Parsed as: {}", sqlNode.getClass().getSimpleName());
                logger.info("Statement kind: {}", sqlNode.getKind());
                logger.info("---");

            } catch (Exception e) {
                logger.error("Error parsing DDL: {}", sql, e);
            }
        }
    }

    /**
     * Demo 4: SQL validation and error handling
     */
    private void sqlValidation() {
        logger.info("\n=== Demo 4: SQL Validation ===");

        String[] invalidSqlStatements = {
                "SELECT * FROM", // Missing table name
                "SELECT * FROM users WHERE", // Incomplete WHERE clause
                "SELECT * FROM users GROUP BY", // Missing GROUP BY expression
                "INVALID SQL STATEMENT" // Completely invalid
        };

        for (String sql : invalidSqlStatements) {
            try {
                SqlParser parser = createSqlParser(sql);
                SqlNode sqlNode = parser.parseQuery();
                logger.info("SQL: {} - Parsed successfully (unexpected!): {}", sql, sqlNode.getClass().getSimpleName());

            } catch (Exception e) {
                logger.info("SQL: {} - Parse error (expected): {}", sql, e.getMessage());
            }
            logger.info("---");
        }
    }

    /**
     * Demo 5: SQL dialect conversion
     */
    private void sqlDialectConversion() {
        logger.info("\n=== Demo 5: SQL Dialect Conversion ===");

        String sql = "SELECT u.name, p.title FROM users u JOIN posts p ON u.id = p.user_id WHERE u.active = true";

        try {
            SqlParser parser = createSqlParser(sql);
            SqlNode sqlNode = parser.parseQuery();

            // Convert to different SQL dialects
            SqlDialect ansiDialect = AnsiSqlDialect.DEFAULT;

            logger.info("Original SQL: {}", sql);
            logger.info("Converted to ANSI: {}", sqlNode.toSqlString(ansiDialect));

            // Use the sqlNode to avoid warning
            logger.debug("Parsed node type: {}", sqlNode.getClass().getSimpleName());

        } catch (Exception e) {
            logger.error("Error in dialect conversion: {}", e.getMessage());
        }
    }

    /**
     * Create a configured SqlParser instance
     */
    public SqlParser createSqlParser(String sql) {
        SqlParser.Config config = SqlParser.Config.DEFAULT
                .withLex(Lex.JAVA)
                .withQuoting(Quoting.DOUBLE_QUOTE)
                .withUnquotedCasing(Casing.UNCHANGED)
                .withQuotedCasing(Casing.UNCHANGED)
                .withConformance(SqlConformanceEnum.DEFAULT);

        return SqlParser.create(sql, config);
    }

    /**
     * Additional demo method showing how to work with parsed SQL nodes
     */
    public void demonstrateSqlNodeTraversal(String sql) {
        logger.info("\n=== SQL Node Traversal Demo ===");
        logger.info("SQL: {}", sql);

        try {
            SqlParser parser = createSqlParser(sql);
            SqlNode sqlNode = parser.parseQuery();

            // Recursively traverse the SQL node tree
            traverseSqlNode(sqlNode, 0);

        } catch (Exception e) {
            logger.error("Error traversing SQL node: {}", e.getMessage());
        }
    }

    /**
     * Recursively traverse SQL nodes to show the parse tree structure
     */
    private void traverseSqlNode(SqlNode node, int depth) {
        String indent = "  ".repeat(depth);
        logger.info("{}Node: {} (Kind: {})", indent, node.getClass().getSimpleName(), node.getKind());

        // Traverse child nodes - using reflection to access operands
        try {
            java.lang.reflect.Method getOperandList = node.getClass().getMethod("getOperandList");
            Object operandList = getOperandList.invoke(node);
            if (operandList instanceof java.util.List) {
                @SuppressWarnings("unchecked")
                java.util.List<SqlNode> children = (java.util.List<SqlNode>) operandList;
                for (SqlNode child : children) {
                    if (child != null) {
                        traverseSqlNode(child, depth + 1);
                    }
                }
            }
        } catch (Exception e) {
            // If reflection fails, just log the node without traversing children
            logger.debug("Could not traverse children of node: {}", node.getClass().getSimpleName());
        }
    }

    /**
     * Demo 6: SQL Query Optimization using SQL Parsing
     */
    public void sqlOptimization() {
        logger.info("\n=== Demo 6: SQL Query Optimization with SQL Parsing ===");

        try {
            // For this demo, we'll show the concepts using SQL parsing
            logger.info("SQL Query Optimization Concepts:");
            logger.info("1. Filter Pushdown: Moves filter conditions closer to data sources");
            logger.info("2. Project Optimization: Eliminates redundant column selections");
            logger.info("3. Join Optimization: Reorders joins for better performance");
            logger.info("4. Cost-Based Optimization: Chooses optimal execution plans");

            // Show some optimization examples
            logger.info("\nExample Optimization Rules:");
            logger.info("- FilterProjectTransposeRule: Moves filters through projections");
            logger.info("- ProjectMergeRule: Combines consecutive projections");
            logger.info("- JoinCommuteRule: Reorders join operands");
            logger.info("- FilterJoinRule: Pushes filters through joins");

            // Demonstrate SQL parsing with optimization
            logger.info("\n--- SQL Parsing with Filter Pushdown Example ---");
            demonstrateFilterPushdown();

            // Additional SQL parsing examples
            logger.info("\n--- Additional SQL Parsing Examples ---");
            demonstrateSqlParsingOptimization();

            logger.info("\nOptimization Benefits:");
            logger.info("- Reduced data processing overhead");
            logger.info("- Improved query execution performance");
            logger.info("- Lower memory usage");
            logger.info("- Better resource utilization");

        } catch (Exception e) {
            logger.error("Error in SQL optimization demo: {}", e.getMessage(), e);
        }
    }

    /**
     * Demonstrates filter pushdown optimization using SQL parsing and HepPlanner
     */
    private void demonstrateFilterPushdown() {
        try {
            // Create a simple schema for the demo
            SchemaPlus rootSchema = Frameworks.createRootSchema(true);
            rootSchema.add("SAMPLE", new SampleDataSchema.SampleSchema());

            FrameworkConfig config = Frameworks.newConfigBuilder()
                    .defaultSchema(rootSchema.getSubSchema("SAMPLE"))
                    .build();

            // Define the original SQL query that needs optimization
            String originalSql = "SELECT * FROM (SELECT id, name, age, active FROM users WHERE age > 25) t WHERE active = true";

            logger.info("Original SQL Query:");
            logger.info(originalSql);

            // Parse the SQL query to get the SqlNode
            SqlParser parser = createSqlParser(originalSql);
            SqlNode sqlNode = parser.parseQuery();

            logger.info("\nParsed SQL Node: {}", sqlNode.getClass().getSimpleName());
            logger.info("SQL Kind: {}", sqlNode.getKind());

            // Convert the parsed SQL to a RelNode for optimization
            Planner sqlPlanner = Frameworks.getPlanner(config);
            sqlPlanner.parse(originalSql);
            sqlPlanner.validate(sqlNode);
            RelNode originalQuery = sqlPlanner.rel(sqlNode).project();

            logger.info("\nOriginal Query Plan:");
            logger.info(RelOptUtil.toString(originalQuery));

            // Create a HepPlanner with filter pushdown and merge rules
            HepProgram program = HepProgram.builder()
                    .addRuleInstance(FilterProjectTransposeRule.Config.DEFAULT.toRule())
                    .addRuleInstance(FilterMergeRule.Config.DEFAULT.toRule())
                    .addRuleInstance(ProjectMergeRule.Config.DEFAULT.toRule())
                    .build();

            HepPlanner hepPlanner = new HepPlanner(program);
            hepPlanner.setRoot(originalQuery);
            RelNode optimizedQuery = hepPlanner.findBestExp();

            logger.info("\nOptimized Query Plan (after filter pushdown):");
            logger.info(RelOptUtil.toString(optimizedQuery));

            // Show the difference
            logger.info("\nOptimization Analysis:");
            logger.info("- Original: SQL with nested subquery and separate filter operations");
            logger.info("- Parsed: Converted to RelNode representation for optimization");
            logger.info("- Optimized: Single table scan with combined filter conditions");
            logger.info("- Benefit: Reduced intermediate result sets and improved performance");

        } catch (Exception e) {
            logger.error("Error demonstrating filter pushdown: {}", e.getMessage(), e);
        }
    }

    /**
     * Demonstrates additional SQL parsing examples for optimization
     */
    private void demonstrateSqlParsingOptimization() {
        try {
            // Create a simple schema for the demo
            SchemaPlus rootSchema = Frameworks.createRootSchema(true);
            rootSchema.add("SAMPLE", new SampleDataSchema.SampleSchema());

            FrameworkConfig config = Frameworks.newConfigBuilder()
                    .defaultSchema(rootSchema.getSubSchema("SAMPLE"))
                    .build();

            // Example 1: Complex query with multiple joins
            String complexSql = "SELECT u.name, p.title, o.total_amount FROM users u " +
                    "JOIN posts p ON u.id = p.user_id " +
                    "JOIN orders o ON u.id = o.customer_id " +
                    "WHERE u.active = true AND o.total_amount > 100";

            logger.info("\nExample 1: Complex Join Query");
            logger.info("SQL: {}", complexSql);

            SqlParser parser1 = createSqlParser(complexSql);
            SqlNode sqlNode1 = parser1.parseQuery();
            logger.info("Parsed as: {}", sqlNode1.getClass().getSimpleName());

            // Example 2: Aggregation query
            String aggSql = "SELECT department, COUNT(*) as emp_count, AVG(salary) as avg_salary " +
                    "FROM employees WHERE hire_date > '2020-01-01' " +
                    "GROUP BY department HAVING COUNT(*) > 5 ORDER BY avg_salary DESC";

            logger.info("\nExample 2: Aggregation Query");
            logger.info("SQL: {}", aggSql);

            SqlParser parser2 = createSqlParser(aggSql);
            SqlNode sqlNode2 = parser2.parseQuery();
            logger.info("Parsed as: {}", sqlNode2.getClass().getSimpleName());

            // Example 3: Subquery with EXISTS
            String subquerySql = "SELECT * FROM users u WHERE EXISTS " +
                    "(SELECT 1 FROM orders o WHERE o.customer_id = u.id AND o.total_amount > 1000)";

            logger.info("\nExample 3: Subquery with EXISTS");
            logger.info("SQL: {}", subquerySql);

            SqlParser parser3 = createSqlParser(subquerySql);
            SqlNode sqlNode3 = parser3.parseQuery();
            logger.info("Parsed as: {}", sqlNode3.getClass().getSimpleName());

            // Example 4: Window function
            String windowSql = "SELECT name, salary, department, " +
                    "ROW_NUMBER() OVER (PARTITION BY department ORDER BY salary DESC) as \"rank\" " +
                    "FROM employees WHERE active = true";

            logger.info("\nExample 4: Window Function Query");
            logger.info("SQL: {}", windowSql);

            SqlParser parser4 = createSqlParser(windowSql);
            SqlNode sqlNode4 = parser4.parseQuery();
            logger.info("Parsed as: {}", sqlNode4.getClass().getSimpleName());

            // Demonstrate optimization on one of the parsed queries
            logger.info("\n--- Optimization Example ---");
            Planner sqlPlanner = Frameworks.getPlanner(config);
            sqlPlanner.parse(complexSql);
            sqlPlanner.validate(sqlNode1);
            RelNode originalQuery = sqlPlanner.rel(sqlNode1).project();

            logger.info("Original Query Plan for Complex Join:");
            logger.info(RelOptUtil.toString(originalQuery));

            // FrameworkConfig cfg = Frameworks.newConfigBuilder()
            // .ruleSets(
            // RuleSets.ofList(
            // CoreRules.FILTER_PROJECT_TRANSPOSE,
            // CoreRules.PROJECT_FILTER_TRANSPOSE,
            // CoreRules.FILTER_MERGE,
            // CoreRules.FILTER_INTO_JOIN,
            // CoreRules.FILTER_INTO_JOIN,
            // CoreRules.PROJECT_TABLE_SCAN
            // )
            // )
            // .build();

            // Apply basic optimization rules
            HepProgram program = HepProgram.builder()
                    .addRuleInstance(FilterProjectTransposeRule.Config.DEFAULT.toRule())
                    .addRuleInstance(FilterMergeRule.Config.DEFAULT.toRule())
                    .addRuleInstance(ProjectMergeRule.Config.DEFAULT.toRule())
                    .addRuleInstance(FilterJoinRule.FilterIntoJoinRule.FilterIntoJoinRuleConfig.DEFAULT.toRule())
                    .addRuleInstance(FilterTableScanRule.Config.DEFAULT.toRule())
                    .addRuleInstance(ProjectTableScanRule.Config.DEFAULT.toRule())
                    .build();

            HepPlanner hepPlanner = new HepPlanner(program);
            hepPlanner.setRoot(originalQuery);
            RelNode optimizedQuery = hepPlanner.findBestExp();

            logger.info("\nOptimized Query Plan:");
            logger.info(RelOptUtil.toString(optimizedQuery));

            logger.info("\nSQL Parsing Benefits:");
            logger.info("- Natural SQL syntax is easier to read and maintain");
            logger.info("- Supports complex query structures out of the box");
            logger.info("- Leverages Calcite's robust SQL parser");
            logger.info("- Enables optimization of real-world SQL queries");

        } catch (Exception e) {
            logger.error("Error demonstrating SQL parsing optimization: {}", e.getMessage(), e);
        }
    }

}
