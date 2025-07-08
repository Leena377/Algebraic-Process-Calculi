import scala.concurrent.pilib._

// A simple number‐generator + printer using PiLib
object Main extends Application {
  override def main(args: Array[String]): Unit = {
    val channel = new Chan[Int]

    // Generator: sends n, n−1, …, 1, then a zero to signal “done”
    def generator(n: Int): Unit =
      if (n > 0) choice(
        channel(n) * {
          // print on send
          println(">>> Generator sent: " + n)
          generator(n - 1)
        }
      ) else choice(
        channel(0) * {
          println(">>> Generator sent: 0 (done)")
          ()
        }
      )

    // Printer: receives numbers until 0, printing each
    def printer: Unit =
      choice(
        channel * { x: Int =>
          if (x > 0) {
            println("<<< Printer got: " + x)
            printer
          } else {
            println("<<< Printer got: 0 — exiting.")
          }
        }
      )

    // Spawn both in parallel
    spawn < generator(5) | printer >
    
  }
}
