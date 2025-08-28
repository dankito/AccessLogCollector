<script lang="ts">
  import Card from "../form/Card.svelte"
  import TextInput from "../form/TextInput.svelte"
  import {GetDistributionsFilter} from "../../../ts/model/GetDistributionsFilter"

  let { filterChanged }: { filterChanged: ((filter: GetDistributionsFilter) => void) | null } = $props()

  let excludedCities: string = $state("")
  let excludedCountries: string = $state("")
  let excludedIps: string = $state("")

  let userAgentFilter: string = $state("")

  function onChange() {
    if (filterChanged) {
      filterChanged(new GetDistributionsFilter(split(excludedIps), split(excludedCountries), split(excludedCities),
        isBlank(userAgentFilter) ? null : userAgentFilter))
    }
  }

  function split(value: string): string[] {
    if (isBlank(value)) {
      return []
    } else {
      return value.split(',').map(val => val.trim()).filter(val => isBlank(val) == false)
    }
  }

  function isBlank(string: string): boolean {
    return !string || string.trim().length === 0
  }
</script>


<Card classes="w-full max-sm:grid max-sm:grid-cols-2 md:flex md:justify-evenly md:gap-x-3 mb-3 p-1.5">
  <TextInput label="Exclude countries" bind:value={excludedCountries} {onChange} placeholder="Countries to exclude, comma separated"
             containerClasses="w-full" labelClasses="shrink-0" inputClasses="w-full" />
  <TextInput label="Exclude cities" bind:value={excludedCities} {onChange} placeholder="Cities to exclude, comma separated"
             containerClasses="w-full" labelClasses="shrink-0" inputClasses="w-full" />

  <TextInput label="Exclude IPs" bind:value={excludedIps} {onChange} placeholder="IP addresses to exclude, comma separated"
             containerClasses="w-full" labelClasses="shrink-0" inputClasses="w-full" />
  <TextInput label="Filter UserAgent" bind:value={userAgentFilter} {onChange} placeholder=""
             containerClasses="w-full" labelClasses="shrink-0" inputClasses="w-full" />
</Card>