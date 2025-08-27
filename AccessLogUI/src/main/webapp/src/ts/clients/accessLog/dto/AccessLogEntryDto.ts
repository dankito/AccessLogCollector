import {LocationDto} from "./LocationDto"

export class AccessLogEntryDto {

  constructor(
    readonly timestamp: string,
    readonly callerIpAddress: string, readonly userAgent: string | null, readonly path: string, readonly statusCode: number,
    readonly username: string | null, readonly upstream: string | null, readonly bytesSent: number | null,
    readonly location: LocationDto | null,
    readonly source: string, readonly sourceType: string, // TODO: map to enum
  ) { }

}