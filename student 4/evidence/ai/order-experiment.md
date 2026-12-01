# AI-assisted testing draft and experiment plan
Tool: ChatGPT. User supplied the QuickCart project instructions, starter ZIP, and teammate's requested scenarios (successful orders, insufficient and exact stock, multi-item, payments, interactions, quoted total, JUnit/Mockito/jqwik/PIT).
Relevant generated output: the new Order*Test.java and InMemoryInventoryTest.java files, tools/OrderProbe.java and ORDER_TESTING.md. The assistant generated these after reading the source and specification. This is AI-assisted work, not a completed controlled experiment.

Suggested experiment: before adopting the generated tests, write and run your own baseline on the chosen component; preserve baseline tests and reports. Add selected AI-generated tests, rerun the same coverage/PIT configuration and compare. If your teammate already ran an experiment, coordinate to avoid duplicating it.

Preliminary evaluation to verify yourself: useful cases include checking interaction order and preserving inventory for a later unavailable item. Mocked pricing isolates order defects; an independent integration total avoids relying entirely on the implementation as oracle. The initial AI draft mixed known-failing and passing tests, which would block a clean PIT baseline; the delivered draft separates them. The AI did not establish concurrency or duplicate-line semantics. The provided source already labels the two seeded order defects, so the AI did not independently discover them. A plain Java probe reproduced both; the JUnit suite, jqwik and PIT could not be run in the assistant environment because Maven/dependencies were unavailable. Do not invent coverage or mutation results. Retain your own human review and actual experiment results here.

## Completed Experiment - November 30, 2026

### Experimental Method
A retrospective controlled comparison was performed
using the same production implementation, Java 17,
Maven configuration and JaCoCo version.

Control: Original SmokeTest only.
Treatment: SmokeTest plus AI-assisted passing
order and inventory tests.

### Measured Results
Metric              Before    After
Instructions        40%       74%
Branches            23%       48%
Lines               38/77     62/77
Methods             8/17      15/17
Classes             5/10      9/10

Infrastructure instruction and branch coverage
increased from 0% to 100%.

### Critical Evaluation
The AI-assisted suite improved structural coverage
and provided meaningful boundary, interaction,
integration and property-based tests.

The passing order suite achieved 21 successful test
executions and 200 successful generated property inputs.

Six specification-based defect tests failed as
expected, confirming two seeded production defects.

PIT killed 13 of 14 mutants in the selected order
and inventory implementations.

The surviving conditional-boundary mutant corrects
the existing exact-stock defect. Enforcing incorrect
behaviour merely to kill this mutant was rejected.

### AI Limitations
The generated tests required local execution and
environment troubleshooting. Java 27 caused Mockito
errors, which were resolved by switching to Java 17.

The comparison measures improvement over the starter
suite, not superiority over independently written
human tests.

No before-and-after mutation improvement attributable
to AI was measured. The 93% mutation score represents
the assisted passing suite only.

The AI did not independently discover the seeded
defects because they were labelled in the source.
Its tests provided automated reproduction evidence.

Concurrency, real payment gateway failures and
duplicate-product semantics remain insufficiently tested.

AI-generated tests should not be trusted without
reviewing their assertions against the specification
and executing them.

### Evidence Locations
- evidence/ai/starter-coverage/
- evidence/ai/assisted-coverage/
- evidence/mutation/baseline/
- evidence/defects/reports/
- src/test/java/edu/testing/quickcart/

