export class UpstreamDto {

  constructor(readonly ingressNamespace: string | null, readonly serviceName: string | null) { }

}