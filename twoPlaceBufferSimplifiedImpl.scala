import scala.concurrent.pilib._

object twoPlaceBufferSimplifiedImpl extends Application {

  def Buffer[A](put: Chan[A], get: Chan[A]) {
    def B0: Unit = choice (
      put * (x => B1(x))
    )

    def B1(x: A): Unit = choice (
      get(x) * (B0),
      put * (y => B2(x, y))
    )

    def B2(x: A, y: A): Unit = choice (
      get(x) * (B1(y))
    )
    B0
  }

  val random = new util.Random()

  def Producer(n: Int, put: Chan[String]) {
    Thread.sleep(random.nextInt(1000))
    val msg = "" + n
    choice (put(msg) * {})
    Producer(n + 1, put)
  }

  def Consumer(get: Chan[String]) {
    Thread.sleep(random.nextInt(1000))
    choice (get * { msg => () })
    Consumer(get)
  }

  val put = new Chan[String]
  put.attach(s => println("put " + s))
  val get = new Chan[String]
  get.attach(s => println("get " + s))

  spawn < Producer(0, put) | Buffer(put, get) | Consumer(get) >
}