import {LocationDto} from "./LocationDto"
import {UpstreamDto} from "./UpstreamDto"

export class AccessLogEntryDto {

  constructor(
    readonly timestamp: string,
    readonly clientIpOrDomain: string, readonly userAgent: string | null,
    readonly httpMethod: string, readonly requestedPath: string,
    readonly username: string | null, readonly requestedDomain: string | null,
    readonly upstream: UpstreamDto | null,
    readonly responseStatusCode: number, readonly responseBodyBytes: number | null,
    readonly location: LocationDto | null,
    readonly source: string, readonly sourceType: string, // TODO: map to enum
  ) { }

}