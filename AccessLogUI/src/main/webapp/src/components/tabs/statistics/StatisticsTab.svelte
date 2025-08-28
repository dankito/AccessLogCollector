<script lang="ts">
  import Card from "../../common/form/Card.svelte"
  import PieChart from "../../common/charts/PieChart.svelte"
  import {PieChartSegment} from "../../common/charts/PieChartSegment"
  import {AccessLogApiClient} from "../../../ts/clients/accessLog/AccessLogApiClient"
  import {DI} from "../../../ts/service/DI"
  import {AllDistributions} from "../../../ts/model/AllDistributions"
  import {onMount} from "svelte"
  import {PropertyDistribution} from "../../../ts/model/PropertyDistribution"
  import {GetDistributionsFilter} from "../../../ts/model/GetDistributionsFilter"
  import AccessLogFilterBar from "../../common/filter/AccessLogFilterBar.svelte"

  let countrySegments: PieChartSegment[] = $state([])
  let citySegments: PieChartSegment[] = $state([])

  let ipSegments: PieChartSegment[] = $state([])
  let userAgentSegments: PieChartSegment[] = $state([])

  let pathSegments: PieChartSegment[] = $state([])

  const client: AccessLogApiClient = DI.accessLogApiClient

  onMount(updateDistributions)

  function updateDistributions(filter: GetDistributionsFilter | null = null) {
    client.getAllDistributions(filter)
      .then(retrievedDistributions)
  }

  function retrievedDistributions(distributions: AllDistributions) {
    countrySegments = mapDistributions(distributions.countryDistribution)
    citySegments = mapDistributions(distributions.cityDistribution)

    ipSegments = mapDistributions(distributions.ipDistribution)
    userAgentSegments = mapDistributions(distributions.userAgentDistribution)

    pathSegments = mapDistributions(distributions.pathDistribution)
  }

  function mapDistributions(distributions: PropertyDistribution[]) {
    return distributions.map(distribution => new PieChartSegment(distribution.value ?? "unknown", distribution.count))
  }
</script>

<div class="w-full h-full flex-col">
  <div class="shrink-0">
    <AccessLogFilterBar filterChanged={updateDistributions} />
  </div>

  <Card classes="flex-1 w-full h-full min-h-[450px] flex md:justify-center gap-y-6 max-sm:flex-col md:flex-wrap
                 max-h-[calc(100dvh-1rem-40px-0.25rem-104px-0.75rem)] md:max-h-[calc(100dvh-1rem-40px-0.5rem-62px-0.75rem)] mb-1 p-2 lg:p-4 overflow-y-auto">
    {#if countrySegments.length}
      <PieChart title="Countries" segments={ countrySegments } />
    {/if}
    {#if citySegments.length}
      <PieChart title="Cities" segments={ citySegments } />
    {/if}

    {#if ipSegments.length}
      <PieChart title="IP Addresses" segments={ ipSegments } />
    {/if}
    {#if userAgentSegments.length}
      <PieChart title="User Agents" segments={ userAgentSegments } />
    {/if}

    {#if pathSegments.length}
      <PieChart title="Paths" segments={ pathSegments } />
    {/if}
  </Card>
</div>