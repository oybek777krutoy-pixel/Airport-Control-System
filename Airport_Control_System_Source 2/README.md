## Team Members

| Full name | Student ID |
| 1 | Gafurov Umidjon | B0610058 |
| 2 | Abdumannopov Ravshan | B0610043 |
| 3 | Muxitdinov Amirxo’ja | B0610071 |
| 4 | Klementev Rodion | B0610070 |
| 5 | Xudaybergenov Oybek | B0610062 |
| 6 | Asadbek Raxmonberdiev | B0610044 |
| 7 | Normukhammadov Kamronbek | B0610069 |

## Description

The program manages incoming and outgoing passenger and cargo flights. It supports runway assignment, landing and departure status changes, simplified weather restrictions, airport statistics, and saving/loading flight records in a text file.

### Windows PowerShell

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac --release 17 -encoding UTF-8 -d out src\*.java
java -cp out Main
```

## Run Tests

```bash
javac --release 17 -Xlint:all -Werror -encoding UTF-8 -d out src/*.java tests/*.java
java -cp out AirportSystemTest
```