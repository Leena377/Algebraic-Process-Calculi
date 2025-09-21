import scala.concurrent.pilib._

object Main1 extends Application {

  class Channel extends Chan[Channel]

  def Buffer(put: Channel, get: Channel): Process = {
    def B0: GP[Process] = put * { x => B1(x) }

    def B1(x: Channel): GP[Process] = choice(
      get(x) * B0,
      put * { y => B2(x, y) }
    )

    def B2(x: Channel, y: Channel): GP[Process] = get(x) * B1(y)

    B0
  }

  def Producer(put: Channel, get: Channel): GP[Process] = {
    val x = new Channel
    put(x) * Producer(put, get)
  }

  def Consumer(put: Channel, get: Channel): GP[Process] = {
    get * { x => Consumer(put, get) }
  }

  val put = new Channel
  val get = new Channel

  spawn < Producer(put, get) | Buffer(put, get) | Consumer(put, get) >
}
