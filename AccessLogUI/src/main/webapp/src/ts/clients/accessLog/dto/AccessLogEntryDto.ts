import {LocationDto} from "./LocationDto"

export class AccessLogEntryDto {

  constructor(
    readonly timestamp: string,
    readonly clientIpOrDomain: string, readonly userAgent: string | null,
    readonly httpMethod: string, readonly requestedPath: string,
    readonly username: string | null, readonly requestedDomain: string | null,
    readonly responseStatusCode: number, readonly responseBodyBytes: number | null,
    readonly upstream: string | null,
    readonly location: LocationDto | null,
    readonly source: string, readonly sourceType: string, // TODO: map to enum
  ) { }

}