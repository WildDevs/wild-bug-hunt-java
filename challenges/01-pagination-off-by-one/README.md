# 01-pagination-off-by-one: The last page is short

## Scenario

A list endpoint slices a page with an end index that is one too small. Full pages lose their last item; short pages can hide the bug.

## Your task

Fix `Pagination.paginate` so a full page contains exactly `pageSize` items.

Do not edit the tests. The passing behavior must stay correct.

## Run

```bash
./scripts/bug-hunt.sh check 01-pagination-off-by-one
```

On Windows: `scripts\bug-hunt.cmd check 01-pagination-off-by-one`.

## Expected behavior

The page contains the requested range, the last page is short, and a page after the end is empty.

## Hint

```bash
./scripts/bug-hunt.sh hint 01-pagination-off-by-one
```

On Windows: `scripts\bug-hunt.cmd hint 01-pagination-off-by-one`.
