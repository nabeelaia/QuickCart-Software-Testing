# Pricing and Model Testing Contribution

## Testing Scope

The pricing testing portion focuses on PricingService and its supporting model classes, including Product, CartItem, Coupon, CustomerTier and OrderQuote.

The objective was to verify the application's behaviour against PROJECT_SPECIFICATION.md, identify defects and evaluate the effectiveness of the test suite using structural coverage.

## Testing Strategy

- **Boundary Value Analysis:** Tested values immediately below, at and above the bulk discount, coupon eligibility and free shipping thresholds. Coupon start and expiration dates were also tested.
- **Equivalence Partitioning:** Evaluated valid and invalid quantities, product prices, customer tiers and supported provinces.
- **Parameterized Testing:** Used JUnit 5 parameterized tests to execute multiple input combinations without duplicating test methods.
- **Black-Box Testing:** Derived expected results from the behavioural specification.
- **White-Box Testing:** Examined conditional logic and used JaCoCo to identify uncovered branches.
- **Negative Testing:** Used assertThrows to verify that invalid inputs were rejected.
- **Logic Testing:** Evaluated individual conditions within the Product validation predicate.

## Test Implementation

### PricingServiceTest.java

Contains 39 test scenarios covering:

- Single and multiple product subtotal calculations
- Bulk discount boundaries
- GOLD customer discounts
- Combined discounts
- Coupon eligibility and validity dates
- Nonnegative merchandise totals
- Free shipping thresholds
- Provincial tax rates
- Tax rounding and final total calculations
- Input validation

### ModelValidationTest.java

Contains five additional test scenarios covering:

- Blank coupon codes
- Negative coupon amounts
- Invalid coupon date ranges
- Blank product identifiers
- Blank product names

These tests were added after reviewing the initial structural coverage report.

## Execution Instructions

Run from the directory containing pom.xml using JDK 17 or later and Maven.

```sh
mvn test -Dtest=PricingServiceTest,ModelValidationTest
```

Generate coverage while retaining specification-based failures:

```sh
mvn clean test jacoco:report -Dtest=PricingServiceTest,ModelValidationTest -Dmaven.test.failure.ignore=true
```

Open the coverage report:

```sh
open target/site/jacoco/index.html
```

The failure-ignore option permits coverage report generation without changing or suppressing the recorded assertion failures.

## Verified Testing Results

Testing was conducted on November 29 and 30, 2026, using IntelliJ IDEA, Java, Maven, JUnit 5 and JaCoCo 0.8.12.

| Test Suite | Executed | Passed | Failed |
|---|---:|---:|---:|
| PricingServiceTest | 39 | 31 | 8 |
| ModelValidationTest | 5 | 5 | 0 |
| Total | 44 | 36 | 8 |

The eight assertion failures correspond to four distinct pricing defects.

## Confirmed Defects

### PR-001: Bulk Discount Boundary

Requirement: Pricing requirement 2.

Testing technique: Boundary value analysis.

A product priced at $10.00 was tested with quantities of 9, 10 and 11.

- Expected merchandise at quantity 10: $95.00
- Actual merchandise: $100.00
- Cause: The implementation uses quantity > 10 instead of quantity >= 10.
- Impact: Eligible customers do not receive the required discount.

### PR-002: Coupon Date Inclusivity

Requirement: Pricing requirement 4.

Testing technique: Boundary value analysis.

An $80.00 purchase with a $10.00 coupon was tested on the coupon's start and expiration dates.

- Expected merchandise: $70.00
- Actual merchandise: $80.00
- Cause: The implementation excludes both boundary dates.
- Impact: Valid coupons are rejected.

### PR-003: Free Shipping Threshold

Requirement: Pricing requirement 6.

Testing technique: Boundary value analysis.

Merchandise values of $99.99, $100.00 and $100.01 were tested.

- Expected shipping at $100.00: $0.00
- Actual shipping: $8.99
- Cause: The implementation requires merchandise to exceed $100.00 rather than meet or exceed it.
- Impact: Eligible customers are incorrectly charged shipping.

### PR-004: Incorrect Taxable Amount

Requirement: Pricing requirements 7 and 8.

Testing technique: Specification-based testing.

Tax was evaluated using $50.00 merchandise and $8.99 shipping.

| Province | Expected Tax | Actual Tax |
|---|---:|---:|
| ON | $7.67 | $6.50 |
| BC | $7.08 | $6.00 |
| AB | $2.95 | $2.50 |

The Ontario final total was expected to be $66.66 but returned $65.49.

Cause: Shipping is excluded from the taxable amount.

Impact: Tax and final order totals are calculated incorrectly.

## JaCoCo Coverage

### PricingService

| Coverage Metric | Result |
|---|---:|
| Instructions | 207/207 (100%) |
| Branches | 26/26 (100%) |
| Lines | 36/36 (100%) |
| Methods | 5/5 (100%) |

### Model Coverage Improvement

Initial coverage analysis identified untested validation branches within Coupon and Product. Five additional scenarios were implemented to exercise these conditions.

| Metric | Before | After |
|---|---:|---:|
| Instruction coverage | 85% | 100% |
| Branch coverage | 64% | 100% |
| Line coverage | 100% | 100% |

Final model package coverage included all 141 measured instructions, 14 branches and 17 executable lines.

## Combined Project Results

Following integration with the ordering and inventory test suites:

- Total test executions: 72
- Passing tests: 58
- Specification-based failures: 14
- Execution errors: 0
- Skipped tests: 0
- Distinct confirmed defects: 6
- Project-wide instruction coverage: 100%
- Project-wide branch coverage: 100%
- Project-wide line coverage: 100%

## AI Assistance

ChatGPT assisted with test design, JUnit test generation, troubleshooting and coverage interpretation. Test results were obtained through local execution and evaluated against the behavioural specification.

Additional AI assistance documentation is maintained in the evidence/ai directory.

## Limitations

Complete structural coverage does not establish exhaustive correctness. Additional input combinations, extreme monetary values and interactions between pricing rules may reveal further defects.

The identified specification violations were retained as failing tests rather than changing assertions to match incorrect application behaviour.

The results demonstrate the importance of combining specification-based testing with structural coverage analysis.