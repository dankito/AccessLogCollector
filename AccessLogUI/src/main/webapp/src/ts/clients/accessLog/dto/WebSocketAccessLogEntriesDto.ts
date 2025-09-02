import {AccessLogEntryDto} from "./AccessLogEntryDto"

export class WebSocketAccessLogEntriesDto {

  // TODO: map to enum WebSocketMessageType
  constructor(readonly type: string, readonly entries: AccessLogEntryDto[]) { }

}