# MediTrack: Setup Instructions

## 1. Prerequisites
- Operating system: Windows 11
- JDK: OpenJDK 25 (Azul Zulu)
- IDE: IntelliJ IDEA (optional; the project also builds from the command line)
- Git

## 2. Install the JDK
1. Download the JDK
2. Run the installer and note the install folder.
3. Confirm JAVA_HOME and PATH in environment variables

## 3. Verify the installation
```
java --version
javac --version
```


`java` is the launcher that runs programs on the JVM. `javac` is the compiler, and it ships only with the JDK.

## 4. JDK vs JRE vs JVM
- JVM: executes bytecode.
- JRE: the JVM plus the standard class libraries.
- JDK: the JRE plus development tools (`javac`, `jar`, `javadoc`).
- This install is the full JDK, which already includes the runtime, so no separate JRE is needed.

## 5. Clone and build
```
git clone https://github.com/Nithin-Madhu/mediTrack.git
cd mediTrack
git checkout feature/meditrack-implementation
mkdir out\cli
javac -d out\cli src\com\airtribe\meditrack\Main.java
java -cp out\cli com.airtribe.meditrack.Main
```
