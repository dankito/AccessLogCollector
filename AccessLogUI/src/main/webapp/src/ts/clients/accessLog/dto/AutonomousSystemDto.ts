export class AutonomousSystemDto {

  constructor(
    readonly name: string,
    readonly organization: string | null, readonly domain: string | null,
  ) { }

}