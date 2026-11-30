# Solar Calculator

## Project goal
A Java command-line app that estimates how much of a household's electricity could be covered by solar panels, and how much CO₂ that would avoid each year. It uses the PVWatts API from NLR (formerly NREL) for solar production, so users can see what a utility bill doesn't show: how much of their power could come from the sun and what that means for emissions.

## MVP scope
- Enter a location (latitude and longitude), a system size in kW, and 12 months of electricity usage in kWh
- Fetch monthly solar production from the PVWatts v8 API
- Print a table of monthly production, usage, and coverage
- Print annual production and annual CO₂ avoided
- Unit tests for the calculations

## Future plans
- JavaFX window with an input form
- Bar chart of monthly solar production vs. usage
- Compare several system sizes (for example 3, 6, and 9 kW) in one chart
- Cache API responses in a local JSON file so the app works offline
- Simple tree-shading adjustment (a shade-level setting that reduces production)

## Tech stack
- Java 17+ and Maven
- Gson (JSON parsing)
- JUnit (unit tests)
- Java's built-in `HttpClient` (API requests)
- PVWatts v8 API (NLR) and EPA emission factors
- Git and GitHub

## How to run
1. Install Java 17 or newer and Maven.
2. Get a free API key at https://developer.nlr.gov/signup
3. In your terminal, set the key (never commit it to the repo):
   ```bash
   export NLR_API_KEY="your-key-here"
   ```
4. From the project folder, build and run in the same terminal:
   ```bash
   mvn compile
   mvn exec:java -Dexec.mainClass=Main
   ```
5. Enter latitude, longitude, system size (kW), and the 12 monthly usage values (kWh) when prompted.

## Example output
Input: West Lafayette, IN (40.43, -86.91), a 6 kW system, and 900 kWh used every month.

```
Month  Solar (kWh)  Usage (kWh)   Coverage
Jan          455.7        900.0      50.6%
Feb          498.9        900.0      55.4%
Mar          706.4        900.0      78.5%
Apr          762.4        900.0      84.7%
May          858.3        900.0      95.4%
Jun          881.9        900.0      98.0%
Jul          943.3        900.0     104.8%
Aug          867.6        900.0      96.4%
Sep          777.3        900.0      86.4%
Oct          596.5        900.0      66.3%
Nov          474.1        900.0      52.7%
Dec          366.9        900.0      40.8%

Annual solar production: 8189.4 kWh
Annual CO2 avoided: 2866 kg
```

## Testing
```bash
mvn test
```
The tests cover the coverage and emissions calculations, plus edge cases (zero usage, mismatched array lengths, and coverage above 100%).

## Data sources
- Solar production: PVWatts v8 API from NLR (formerly NREL), https://developer.nlr.gov
- Emissions factor: EPA GHG Emission Factors Hub (January 2025), Table 6, eGRID2023 US average total output, 771.5 lb CO₂ per MWh (about 0.35 kg per kWh)

## Limitations
- A month where solar production exceeds usage shows coverage above 100% (for example July above).
- A month with zero usage shows 0% coverage, since the percentage is undefined.
- Only CO₂ is counted. Methane, nitrous oxide, and upstream emissions are not included.
- Panel direction (south), tilt (20°), and system losses (14%) are fixed defaults.
- The emissions factor is the US average, not specific to a region.

## Design documents
- [Eisenhower matrix](docs/eisenhower-matrix.pdf)

## System diagram
![System diagram](docs/system-diagram.png)