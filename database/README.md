# Database files and import safety

The default application path is Docker Compose with MySQL 8.4. On a new Docker volume, Compose initializes the schema in `01-schema.sql` and synthetic products in `02-seed.sql`. Setup creates local credentials and keeps the database in a named volume.

`imports/marketflow-mariadb-export.sql` is the user-supplied export from MariaDB 10.4.32. It includes the `products`, `sales`, and `sale_items` tables and demonstration rows, and it does not contain `CREATE DATABASE` or `USE marketflow`. It is an **alternative import**, not an initializer or migration. Import it only into an empty `marketflow` database after making a private backup of any records that matter.

Example with a local MariaDB client:

```sh
mariadb -u root -p -e "CREATE DATABASE marketflow CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"
mariadb -u root -p marketflow < database/imports/marketflow-mariadb-export.sql
```

In phpMyAdmin, first create and select an empty `marketflow` database, then import the dump. Point `config.properties` at the local server (typically `127.0.0.1:3306`) and use a restricted application account. Do not run `01-schema.sql` or `02-seed.sql` against this imported database; choose either the pre-existing dump or the Docker initialization route, not both.

The MariaDB dump has not been imported or integration-tested by this final sandbox run. Compatibility should be verified against a disposable database copy before relying on it. The code's documented/automated full integration test path uses MySQL 8.4.
