
import scala.concurrent.pilib._

// This object serves as the entry point for the Scala application.
// By extending Application, all code within its body will be executed on startup.
object Main extends Application {

  // --- Part 1: Two-Place Buffer & Value-Passing Demo (with Integers) ---

  println("--- Demo 1: Two-Place Buffer & Value-Passing ---")

  // The Buffer process definition, adapted from the scientific paper.
  // It uses PiLib's Chan, choice, and * (dot) operators.
  def Buffer[a](put: Chan[a], get: Chan[a]): Unit = {
    // B0: Buffer is empty, waiting for an item to put.
    def B0: Unit = {
      println("Buffer: B0 (empty)")
      choice(put * { x => println("Buffer: B0 -> B1" + x); B1(x) })
    }

    // B1: Buffer contains one item 'x'. Can either get 'x' or put a new item 'y'.
    def B1(x: a): Unit = choice ( get(x) * B0, put * { y => B2(x, y) } );

    // B2: Buffer contains two items 'x' and 'y'. Can only get the first item 'x'.
    // After getting 'x', 'y' becomes the new first item in B1.
    def B2(x: a, y: a): Unit = choice ( get(x) * B1(y) );

    // Start the buffer in its initial empty state.
    B0
  }

  // Create two channels for integer communication: one for putting, one for getting.
  val putIntChannel = new Chan[Int]
  val getIntChannel = new Chan[Int]

  // Spawn the buffer process in parallel.
  spawn < Buffer(putIntChannel, getIntChannel) >

  // Producer: sends a list of numbers
  def producerInt(values: List[Int]): Unit = values match {
    case x :: xs =>
      println(">>> Producer: Sent " + x)
      choice(putIntChannel(x) * { () => producerInt(xs) })
    case Nil => 
      println(">>> Producer: Finished")
      // Send termination signal or just exit
  }

  // Consumer: receives two numbers
  def consumerInt(n: Int): Unit = if (n > 0) {
    choice(
      getIntChannel * { x: Int =>
        println("<<< Consumer: Received " + x)
        consumerInt(n - 1)
      }
    )
  } else ()

  // Spawn the producer and consumer in parallel.
  spawn < producerInt(List(10, 20)) | consumerInt(2) >

  // Give the concurrent processes some time to execute and interact.
  // Without this, the application might exit before all output is printed.
  Thread.sleep(5000) // Sleep for 1 second
  println("--- Demo 1 Finished ---")
} 