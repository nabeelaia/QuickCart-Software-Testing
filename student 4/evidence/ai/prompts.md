# QuickCart — AI-assisted testing: selected prompt excerpts

**Tool:** ChatGPT | **Date:** November 30, 2026

## 1. Testing scope and techniques

The following verbatim excerpt from the initial project-help request contains the testing requirements supplied to ChatGPT. Team logistics and unrelated introductory material are omitted. This is a curated excerpt, not a standalone prompt written after the experiment.

> For your portion, you'll need to focus on OrderService, InventoryService, InMemoryInventory, PaymentGateway and OrderResult.
>
> Make sure you cover the following scenarios:
>
> - Successful order processing
> - Insufficient inventory
> - Order quantity exactly equal to available inventory
> - Multiple items in an order
> - Successful and declined payments
> - Verifying that payment is not attempted when inventory is insufficient
> - Verifying that inventory is reserved only after successful payment
> - Verifying that inventory remains unchanged when payment fails
> - Verifying that payment authorization uses the quoted total
>
> Please incorporate the following testing techniques from our course:
>
> - Boundary value analysis
> - Equivalence partitioning
> - JUnit unit and parameterized testing
> - Mockito mocking and interaction verification
> - Integration testing
> - jqwik property-based testing
> - PIT mutation testing
>

## 2. Source material provided

The corrected Fall 2026 project instructions (`ST_QA_QuickCart_Project_Instructions (1).pdf`) and `QuickCart_Student_Starter.zip` were supplied in a follow-up message, superseding an incorrect earlier assignment PDF. ChatGPT used these materials and the above requirements to generate the initial order-testing suite.

## 3. Evaluation inputs

Subsequent user messages supplied screenshots of local Maven execution, JaCoCo coverage, PIT mutation reports and defect-test failures. These inputs supported troubleshooting and interpretation of the generated tests. The starter-only versus assisted-suite coverage comparison was conducted retrospectively after generation.

See `relevant-output.md` for the retained generated code and response excerpts, and `order-experiment.md` for the experiment results and limitations.
