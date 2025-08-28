import type {WebClient} from "../web/WebClient"
import {AccessLogEntryDto} from "./dto/AccessLogEntryDto"
import {AllDistributions} from "../../model/AllDistributions"

export class AccessLogApiClient {

  constructor(private readonly webClient: WebClient) { }


  async getLogEntries(): Promise<AccessLogEntryDto[]> {
    return this.webClient.get("/log-entries")
  }


  /*      Statistics      */

  async getAllDistributions(): Promise<AllDistributions> {
    return this.webClient.get("/log-entries/distributions")
  }

}