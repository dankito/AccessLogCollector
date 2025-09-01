import type {WebClient} from "../web/WebClient"
import {AccessLogEntryDto} from "./dto/AccessLogEntryDto"
import {AllDistributions} from "../../model/AllDistributions"
import {GetDistributionsFilter} from "../../model/GetDistributionsFilter"

export class AccessLogApiClient {

  constructor(private readonly webClient: WebClient) { }


  async getLogEntries(filter: string | null = null): Promise<AccessLogEntryDto[]> {
    if (filter) {
      return this.webClient.get(`/log-entries?filter=${encodeURIComponent(filter)}`)
    } else {
      return this.webClient.get("/log-entries")
    }
  }


  /*      Statistics      */

  async getAllDistributions(filter: GetDistributionsFilter | null = null): Promise<AllDistributions> {
    const queryParams = new Map<string, string>()
    if (filter?.excludedCities?.length) {
      queryParams.set("excludeCity", filter!!.excludedCities.join(","))
    }
    if (filter?.excludedCountries?.length) {
      queryParams.set("excludeCountry", filter!!.excludedCountries.join(","))
    }
    if (filter?.excludedIPs?.length) {
      queryParams.set("excludeIP", filter!!.excludedIPs.join(","))
    }
    if (filter?.userAgentFilter) {
      queryParams.set("filterUserAgent", filter!!.userAgentFilter)
    }

    if (filter && filter?.top != 10) { // 10 is the default value
      queryParams.set("top", filter!!.top.toString())
    }

    return this.webClient.get("/log-entries/distributions" + this.createQueryParameterString(queryParams))
  }

  private createQueryParameterString(queryParams: Map<string, string>): string {
    if (queryParams.size) {
      return "?" + Array.from(queryParams, ([key, value]) => `${key}=${value}`)
        .join("&")
    } else {
      return ""
    }
  }
}