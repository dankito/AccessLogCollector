import {LogService} from "../../service/LogService"
import {WebSocketAccessLogEntriesDto} from "./dto/WebSocketAccessLogEntriesDto"

export class AccessLogEntriesWebSocketClient {

  private webSocket: WebSocket

  private reconnectTimeout = 1000 // start with 1s, grow backoff

  constructor(private readonly baseUrl: string, private readonly log: LogService) {
    this.webSocket = this.connect()
  }


  getLogEntriesContinuously(filter: string | null = null, callback: (message: WebSocketAccessLogEntriesDto) => void) {
    if (this.webSocket.readyState == WebSocket.OPEN) {
      this.doGetLogEntriesContinuously(filter, callback)
    } else {
      this.webSocket.addEventListener("open", () => this.doGetLogEntriesContinuously(filter, callback), { once: true })
    }
  }

  private doGetLogEntriesContinuously(filter: string | null = null, callback: (message: WebSocketAccessLogEntriesDto) => void) {
    this.webSocket.send(filter ?? "")

    this.webSocket.onmessage = (event) => {
      const entries = JSON.parse(event.data)

      callback(entries)
    }
  }


  private connect(): WebSocket {
    this.webSocket = new WebSocket(`${this.baseUrl.replace("http", "ws")}/log-entries/live`)

    this.webSocket.onopen = () => this.log.info("Opened WebSocket connection")

    this.webSocket.onerror = (event) => this.log.error("Error on WebSocket connection", event)

    this.webSocket.onclose = (event) => {
      this.log.info(`Closed WebSocket connection: ${event.code} ${event.reason}`)
      this.reconnect()
    }

    return this.webSocket
  }

  private reconnect() {
    setTimeout(() => this.connect(), this.reconnectTimeout)
    this.reconnectTimeout = Math.min(this.reconnectTimeout * 2, 30000) // exponential backoff
  }

}