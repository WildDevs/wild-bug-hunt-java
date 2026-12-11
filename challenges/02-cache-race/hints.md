# Hints

## Hint 1

Call `get` twice before the loader future completes. How many times does the loader run?

## Hint 2

Both callers see an empty cache because neither load has stored a value yet.

## Hint 3

Keep a map of in-flight futures. A second caller for the same key awaits the existing future instead of starting a new load.
