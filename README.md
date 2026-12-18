# MediTrack

A Java console application for managing doctors, patients, appointments and
billing at a clinic.

## Prerequisites
See `docs/Setup_Instructions.md` for JDK setup and the JVM internals report
is in `docs/JVM_Report.md`.

## Build and run
```
dir /s /b src\*.java > sources.txt
javac -d out\cli @sources.txt
java -cp out\cli com.airtribe.meditrack.Main
```

To load previously saved data:
```
java -cp out\cli com.airtribe.meditrack.Main --loadData
```

## Run the manual tests
```
java -cp out\cli com.airtribe.meditrack.test.TestRunner
```

## Bonus features implemented
- **A — File I/O & Persistence**: doctors, patients and appointments are
  saved to CSV on exit.
- **D — Java Streams + Lambdas**: `DoctorService.averageFee()` and
  `findBySpecializationStream()`, and
  `AppointmentService.appointmentsPerDoctor()`, all implemented with the
  Stream API.