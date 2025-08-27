import type {WebClient} from "../web/WebClient"
import {AccessLogEntryDto} from "./dto/AccessLogEntryDto"

export class AccessLogApiClient {

  constructor(private readonly webClient: WebClient) { }


  async getLogEntries(): Promise<AccessLogEntryDto[]> {
    return this.webClient.get("/log-entries")
  }

}