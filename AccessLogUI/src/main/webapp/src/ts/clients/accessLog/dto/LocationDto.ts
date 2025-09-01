import {AutonomousSystemDto} from "./AutonomousSystemDto"

export class LocationDto {

  constructor(
    readonly city: string | null, readonly countryIsoCode: string, readonly country: string,
    readonly latitude: number | null, readonly longitude: number | null,
    readonly subdivisionCode: string | null, readonly subdivisionName: string | null,
    readonly autonomousSystem: AutonomousSystemDto | null,
  ) { }

}