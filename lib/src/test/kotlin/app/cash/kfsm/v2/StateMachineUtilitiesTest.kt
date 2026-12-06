package app.cash.kfsm.v2

import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.result.shouldBeSuccess

class StateMachineUtilitiesTest : StringSpec({
  isolationMode = IsolationMode.InstancePerTest

  "mermaid diagram is unstyled when no reachable state is an error state" {
    StateMachineUtilities.mermaid(PlainOrderState.Pending).shouldBeSuccess(
      """
      stateDiagram-v2
      [*] --> Pending
      Pending --> Shipped
      Shipped --> [*]
      """.trimIndent()
    )
  }

  "mermaid diagram styles error states" {
    StateMachineUtilities.mermaid(OrderState.Pending).shouldBeSuccess(
      """
      stateDiagram-v2
      [*] --> Pending
      Confirmed --> Cancelled
      Confirmed --> Shipped
      Pending --> Cancelled
      Pending --> Confirmed
      Shipped --> Delivered
      Shipped --> Lost
      Cancelled --> [*]
      Delivered --> [*]
      Lost --> [*]
      classDef error fill:#fdecea,stroke:#c62828,color:#8e0000
      class Cancelled,Lost error
      """.trimIndent()
    )
  }

  "mermaid diagram styles a non-terminal error state" {
    StateMachineUtilities.mermaid(RetryState.Sending).shouldBeSuccess(
      """
      stateDiagram-v2
      [*] --> Sending
      Retrying --> Sending
      Sending --> Retrying
      Sending --> Sent
      Sent --> [*]
      classDef error fill:#fdecea,stroke:#c62828,color:#8e0000
      class Retrying error
      """.trimIndent()
    )
  }
})

private sealed class PlainOrderState : State<PlainOrderState>() {
  data object Pending : PlainOrderState() {
    override fun transitions() = setOf(Shipped)
  }

  data object Shipped : PlainOrderState() {
    override fun transitions() = emptySet<PlainOrderState>()
  }
}

private sealed class OrderState : State<OrderState>() {
  data object Pending : OrderState() {
    override fun transitions() = setOf(Confirmed, Cancelled)
  }

  data object Confirmed : OrderState() {
    override fun transitions() = setOf(Shipped, Cancelled)
  }

  data object Shipped : OrderState() {
    override fun transitions() = setOf(Delivered, Lost)
  }

  data object Delivered : OrderState() {
    override fun transitions() = emptySet<OrderState>()
  }

  data object Lost : OrderState(), ErrorState {
    override fun transitions() = emptySet<OrderState>()
  }

  data object Cancelled : OrderState(), ErrorState {
    override fun transitions() = emptySet<OrderState>()
  }
}

private sealed class RetryState : State<RetryState>() {
  data object Sending : RetryState() {
    override fun transitions() = setOf(Sent, Retrying)
  }

  data object Retrying : RetryState(), ErrorState {
    override fun transitions() = setOf(Sending)
  }

  data object Sent : RetryState() {
    override fun transitions() = emptySet<RetryState>()
  }
}
