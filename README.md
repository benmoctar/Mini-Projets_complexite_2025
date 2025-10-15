cd src/main/java/fr/amu/m1info
javac *.java
java Sudoku2Sat "534678912672195348198342567859761423426853791713924856961537284287419635345286179" --solve
java Sudoku2Sat "53..7....6..195....98....6.8...6...34..8.3..17...2...6.6....28....419..5....8..79" --solve
java Sudoku2Sat --benchmark benchmark_sudoku_1.txt
java Sudoku2Sat --benchmark benchmark_sudoku_petit_instance.txt
java Sudoku2Sat --benchmark benchmark_sudoku_2.txt
./gradlew run --args="--benchmark src/main/java/fr/amu/m1info/benchmark_sudoku_petit_instance.txt"

