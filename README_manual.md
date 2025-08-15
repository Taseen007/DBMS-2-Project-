# Manual Compilation and Running Guide (No Maven)

## 1. Download Required JARs
Download the following JARs and place them into the `lib/` folder in the project root:

- ojdbc11.jar (Oracle JDBC driver)
- HikariCP-5.1.0.jar
- slf4j-api-2.0.13.jar
- slf4j-simple-2.0.13.jar

---

## 2. Compile All Java Files

Open PowerShell (Windows) or Terminal (Linux/Mac) in the project root and run:

```powershell
# Create a bin directory for compiled classes
mkdir bin

# Compile all Java files, including subfolders, with classpath set to include all JARs
javac -d bin -cp "lib/*" src\main\java\com\iut\bbms\app\Main.java src\main\java\com\iut\bbms\**\*.java
```

If the above fails, try:
```powershell
javac -d bin -cp "lib/*" (Get-ChildItem -Recurse -Filter *.java -Path src\main\java).FullName
```

---

## 3. Run the Application

```powershell
java -cp "bin;lib/*;src\main\resources" com.iut.bbms.app.Main
```

---

**Note:**
- Adjust the `lib` path if you store your JARs elsewhere.
- All dependencies must be downloaded manually.
