# CPU & Disk Scheduling Simulator

Standalone Java Swing application simulating CPU Scheduling (**SJF**, **SRTF**) and Disk Scheduling (**SCAN**, **C-SCAN**) algorithms using only the Java standard library.

## Group Members & Assigned Algorithms
- **Manoah Linuel Dane** — SCAN, C-SCAN (Disk Scheduling)
- **Andrei Isaiah Bryle Co** — SJF (CPU Scheduling)
- **Diana Jhane Tagal** — SRTF (CPU Scheduling)

## Running the Application

Ensure Java (JRE/JDK 8 or higher) is installed, then run:

```bash
java -jar SchedulingSimulator.jar
```

## Building from Source

Compile targeting Java 8 bytecode and package the standalone executable JAR:

```powershell
mkdir build -Force
javac --release 8 -encoding UTF-8 -d build (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
jar cfe SchedulingSimulator.jar com.osproject.Main -C build .
```

## Running Verification Tests

```bash
java -cp SchedulingSimulator.jar com.osproject.test.AlgorithmVerificationTest
```
