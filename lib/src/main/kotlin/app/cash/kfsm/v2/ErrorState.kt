package app.cash.kfsm.v2

/**
 * Marks a state as an error, or non-happy, path of the state machine.
 *
 * [StateMachineUtilities.mermaid] styles error states differently, so transitions into them stand out in the
 * diagram. Mermaid state diagrams can't style individual transitions, so the marker belongs on the destination state.
 *
 * Example:
 * ```kotlin
 * sealed class OrderState : State<OrderState>() {
 *   data object Pending : OrderState() {
 *     override fun transitions() = setOf(Shipped, Cancelled)
 *   }
 *   data object Shipped : OrderState()
 *   data object Cancelled : OrderState(), ErrorState
 * }
 * ```
 */
interface ErrorState
