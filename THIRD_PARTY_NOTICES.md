# Third-party notices

TownyAlerts is licensed under MIT. Its distributable JAR also contains the following unmodified, unrelocated JDBC implementations. This notice is informational and is not legal advice.

## SQLite JDBC

- Version: 3.53.2.1
- Project: [xerial/sqlite-jdbc](https://github.com/xerial/sqlite-jdbc)
- License: Apache License 2.0; the upstream distribution also carries its historical BSD-style `LICENSE.zentus` notice.
- Included texts: `licenses/sqlite-jdbc-LICENSE.txt` and `licenses/sqlite-jdbc-NOTICE.txt`.

## MariaDB Connector/J

- Version: 3.5.10
- Project: [mariadb-corporation/mariadb-connector-j](https://github.com/mariadb-corporation/mariadb-connector-j)
- License: LGPL-2.1-or-later.
- Included text: `licenses/mariadb-connector-j-LICENSE.txt`.

The exact dependency declarations and reproducible Shade configuration remain in `pom.xml`. Neither driver's packages are relocated and their classes are not modified. A distributor or user can rebuild TownyAlerts with another compatible driver version by changing the corresponding Maven dependency and running `mvn clean package`, subject to that version's compatibility and license.
