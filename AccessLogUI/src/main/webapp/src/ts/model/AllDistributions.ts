import {PropertyDistribution} from "./PropertyDistribution"

export class AllDistributions {

  constructor(
    readonly countryDistribution: PropertyDistribution[],
    readonly cityDistribution: PropertyDistribution[],

    readonly ipDistribution: PropertyDistribution[],
    readonly userAgentDistribution: PropertyDistribution[],

    readonly pathDistribution: PropertyDistribution[],
  ) { }

}