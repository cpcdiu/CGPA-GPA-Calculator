# DIU GPA & CGPA Calculator

Offline Android app: Java, XML, Room, Material Components. Minimum SDK 26.

## Run it

1. Unzip, then in Android Studio choose **File > Open** and select the `DIUGPACalculator` folder.
2. Wait for Gradle sync. The first sync needs internet to download Gradle and the libraries. The app itself never uses the internet.
3. If Studio asks, install **Android SDK Platform 35** and use **JDK 17 or newer** for Gradle.
4. Pick a device or emulator (Android 8.0 or newer) and press **Run**.

Unit tests: right-click `GpaCalculatorTest` and choose **Run**, or run `./gradlew test`.

## Manual test checklist

| Step | Expected result |
|---|---|
| Open GPA Calculator with no data | Empty state and "New semester" button |
| New semester "Spring 2026"; add 3 credits at GPA 4.00, 3 credits at 3.00, 1 credit at 3.75 | GPA 3.54, total credits 7 |
| Save a course with all fields empty | Three error messages, nothing saved |
| Enter 0 as credit hours | Credit error |
| New semester "Summer 2026"; add 3 credits at GPA 0.00 | Semester GPA 0.00, CGPA 2.48, completed credits 7, counted credits 10 |
| Edit the 0.00 GPA course to 4.00 | CGPA becomes 3.68 |
| Close the app fully and reopen | All data still there |
| Reset a semester, delete a semester, clear all | A confirmation dialog appears first |
| Turn on airplane mode | Everything works |
| Rotate the screen on each page | No crash; typed course details stay |

## Design choices

- **Course grade** is selected from a list that shows each letter grade and its grade point. Existing custom numeric GPAs are kept available when editing those saved courses.
- **Zero-GPA courses** count in GPA and CGPA but not in "completed credits".
- **Repeated courses:** every saved course is included in the CGPA, as the project brief asks. DIU's published rule counts only the latest attempt, so delete the older entry after a retake.
- **Credit hours** are limited to 20 per course to catch typing mistakes (`utils/InputValidator.java`).

## Grading scale source

The scale matches DIU's published rules and regulations
(https://old.daffodilvarsity.edu.bd/article/rules-and-regulation).
A DIU e-learning page (https://elearn.daffodilvarsity.edu.bd/mod/page/view.php?id=1528427)
lists C = 2.00 and D = 1.00 instead. Confirm which applies to your batch.
