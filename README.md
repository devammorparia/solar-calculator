# Solar Calculator

A Java command-line app that estimates how much of a household's electricity solar panels could cover, and how much CO₂ that would avoid each year.

## The Problem
A utility bill tells you what you paid, but not how much of your electricity could come from the sun or what that means for emissions. This project answers two questions for any location in the US: *how much of my usage could solar cover, month by month?* and *how much CO₂ would that avoid?* It also compares a few system sizes so you can see what a bigger system buys you.

## How It Works
You enter a location (latitude and longitude), a system size in kW, and 12 months of electricity usage in kWh. The app asks NLR's PVWatts API (NLR was formerly NREL) how much a solar system of that size would produce each month at that location. It then compares production to your usage, converts annual production into CO₂ avoided using an EPA emissions factor, and prints the results. After the main table it repeats the API call for 3, 6, and 9 kW systems and prints a comparison.

![System diagram](docs/system-diagram.png)

## Tech Stack
- **Language:** Java 17+
- **Build and tests:** Maven, JUnit
- **Libraries:** Gson (parses the API's JSON), Java's built-in `HttpClient` (makes the API requests)
- **External services and data:** PVWatts v8 API from NLR, EPA GHG Emission Factors Hub (January 2025)
- **Data storage:** none. The app keeps everything in memory. A saved sample API response (`src/test/resources/sample-response.json`) is used only by tests and examples.
- **Tools:** Git and GitHub

## Setup and Running
1. Install Java 17 or newer and Maven (check with `java -version` and `mvn -v`).
2. Get a free API key at https://developer.nlr.gov/signup. The key arrives by email within a minute.
3. Clone the repo:
   ```bash
   git clone https://github.com/devammorparia/solar-calculator.git
   cd solar-calculator
   ```
4. Set your key in the same terminal you'll run the app from. Never commit it to the repo:
   ```bash
   export NLR_API_KEY="your-key-here"
   ```
5. Build and run:
   ```bash
   mvn compile
   mvn exec:java -Dexec.mainClass=Main
   ```
   The first run downloads dependencies, so it takes a bit longer.
6. Enter the values at the prompts. To run the tests:
   ```bash
   mvn test
   ```

### Example
Input: West Lafayette, IN, a 6 kW system, and 900 kWh used every month.

```
=== Solar Calculator ===
Latitude (e.g. 40.43): 40.43
Longitude (e.g. -86.91): -86.91
System size in kW (e.g. 6): 6
Usage for Jan (kWh): 900
... (same for each month through Dec)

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

System size comparison (same usage):
System (kW)    Annual solar (kWh)   Avg coverage   CO2 avoided (kg)
3.0                        4094.7          37.9%               1433
6.0                        8189.4          75.8%               2866
9.0                       12284.0         113.7%               4299
```

## Limitations
- A month where solar production exceeds usage shows coverage above 100% (July above), instead of being capped.
- A month with zero usage shows 0% coverage, since the percentage is undefined.
- Only CO₂ is counted. Methane, nitrous oxide, and upstream emissions are not included.
- Panel direction (south), tilt (20°), and system losses (14%) are fixed defaults.
- The emissions factor is the US average (771.5 lb CO₂ per MWh, from EPA eGRID2023, Table 6 of the EPA GHG Emission Factors Hub), not specific to a region.
- The comparison table always uses 3, 6, and 9 kW, regardless of the size entered at the first prompt.

## Roadmap
- [x] Eisenhower matrix and system diagram
- [x] Set up the GitHub repo and Maven project
- [x] Call the PVWatts API and parse the response with Gson
- [x] Calculate monthly coverage and annual CO₂ avoided
- [x] Command-line input with validation and a summary table
- [x] JUnit tests for the calculations, including edge cases
- [x] System size comparison table (built on a feature branch, then merged)
- [ ] JavaFX window with an input form
- [ ] Bar chart of monthly production vs. usage
- [ ] Cache API responses in a local file so the app works offline
- [ ] Simple tree-shading adjustment
- [ ] Region-specific emissions factors

## Demo
Video walkthrough: https://youtu.be/iK5nyL69aQg

## Design Documents
- [Eisenhower matrix](docs/eisenhower-matrix.pdf)