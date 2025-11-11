# FileMaker JDBC client (sample)

This small Java/Maven project demonstrates how to connect to a FileMaker database via the FileMaker JDBC driver and query the `orjNo` table.

What I created for you
- `pom.xml` - Maven build with an exec plugin to run the sample
- `src/main/java/com/example/filemaker/Main.java` - example code that loads the FileMaker JDBC driver, connects and runs `SELECT * FROM "orjNo"`
- `src/main/resources/config.properties` - connection settings (host, port, database, user, password)

Important: obtain the FileMaker JDBC driver
- The FileMaker JDBC driver (`fmjdbc.jar`) is not distributed here. Obtain it from your FileMaker installation or server.
- Place `fmjdbc.jar` in the project `lib/` directory (create it) OR install it to your local Maven repository.

Run (Windows PowerShell)

1. Put the driver jar in `lib/fmjdbc.jar` (do NOT commit it to Git).
2. Build the project (compiles the code):

```powershell
mvn -DskipTests package
```

3. Run the sample using the jar on the classpath (PowerShell):

```powershell
java -cp "lib/fmjdbc.jar;target/classes;$(mvn -q -Dexec.executable=echo exec:exec | sed -n '1p')" com.example.filemaker.Main
```

Simpler: run with Maven exec plugin (exec plugin needs fmjdbc.jar on the classpath). A straightforward way is:

```powershell
java -cp "lib/fmjdbc.jar;target/classes;target/dependency/*" com.example.filemaker.Main
```

Notes and next steps
- If the FileMaker DB is served via FileMaker Server, ensure the server allows JDBC connections and that the database is hosted.
- If the FileMaker file is open in FileMaker Pro on your mac, ensure the app is configured to allow network sharing and JDBC access.
- The example assumes the DB name is `KATOLOG 11.2025_SON` (you provided this). If connection fails due to the DB name, try renaming to remove spaces or adjust the URL encoding.

Security
- Do not store production credentials in `config.properties`. Use environment variables or a secrets manager.

If you want, I can:
- add a small integration test stub
- show commands to install `fmjdbc.jar` into your local Maven repo
- or try to run the project here to verify compilation

Install the FileMaker JDBC driver into your local Maven repository

1) Place `fmjdbc.jar` into the project `src/resources/` directory (it's already there):

   - `C:\Users\URETIM9\Desktop\Projects\Filemaker-JDBC\src\resources\fmjdbc.jar`

2) Install the jar into your local Maven repo (PowerShell):

```powershell
mvn install:install-file -Dfile=src/resources/fmjdbc.jar -DgroupId=com.filemaker -DartifactId=fmjdbc -Dversion=1.0 -Dpackaging=jar
```

3) The project `pom.xml` already contains a profile that uses the local jar via system scope:

```xml
<profile>
    <id>use-local-jar</id>
    <activation>
        <property>
            <name>useLocalJar</name>
            <value>true</value>
        </property>
    </activation>
    <dependencies>
        <dependency>
            <groupId>com.filemaker</groupId>
            <artifactId>fmjdbc</artifactId>
            <version>1.0</version>
            <scope>system</scope>
            <systemPath>${project.basedir}/src/resources/fmjdbc.jar</systemPath>
        </dependency>
    </dependencies>
</profile>
```

After you have the jar in place you can build and run as usual:

```powershell
mvn -DuseLocalJar=true package
java -cp "src/resources/fmjdbc.jar;target/classes" com.example.filemaker.Main
```

If you prefer I can add a Maven profile to automatically pick up `src/resources/fmjdbc.jar` as a system-scoped dependency, but installing to the local repo is the recommended, portable approach.Helper script
-------------

There's a small PowerShell helper script you can use to either install the jar to your local Maven repo or build with the local jar directly:

```powershell
# Run using the local system-scoped jar (no install):
.\scripts\install-and-run.ps1

# Install to local repo then build:
.\scripts\install-and-run.ps1 -InstallToLocalRepo
```

Notes on profiles
-----------------
If you run Maven with `-DuseLocalJar=true` the `use-local-jar` profile will be activated and the project will reference `src/resources/fmjdbc.jar` directly (system scope). This avoids a missing-artifact error in IDEs when you don't want to install the jar into your local repository.
