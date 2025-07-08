import scala.concurrent.pilib._

// Simulates a cashier system with customers using PiLib
object ShopSimulation extends Application {
  override def main(args: Array[String]): Unit = {
    val cashierChannel = new Chan[String]
    val doneChannel = new Chan[String]

    val customers = List("Alice", "Bob", "Charlie", "Diana")

    // Cashier process: waits for customer names and replies "done"
    def cashier: Unit = choice(
      cashierChannel * { name: String =>
        println("🧾 Cashier: Serving customer " + name)
        choice(
          doneChannel("done") * {
            println("✅ Cashier: Finished serving " + name)
            cashier // keep serving
          }
        )
      }
    )

    // Customer process: sends name, waits for "done"
    def makeCustomer(name: String): Unit = choice(
      cashierChannel(name) * {
        println("👤 " + name + ": Waiting to be served...")
        choice(
          doneChannel * { msg: String =>
            println("🙏 " + name + ": Received '" + msg + "' and leaving.")
          }
        )
      }
    )

    // Combine all customers with the cashier in parallel
    val system = (customers map makeCustomer).foldLeft(cashier)(_ | _)

    spawn < system >
  }
}
