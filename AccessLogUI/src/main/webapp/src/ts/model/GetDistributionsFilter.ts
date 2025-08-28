export class GetDistributionsFilter {

  constructor(
    readonly excludedIPs: string[] = [],
    readonly excludedCountries: string[] = [], readonly excludedCities: string[] = [],
    readonly userAgentFilter: string | null = null,
    readonly top: number = 10,
  ) { }

}