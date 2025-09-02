<script lang="ts">
  import {DI} from "../../../ts/service/DI"
  import {onMount} from "svelte"
  import {AccessLogEntryDto} from "../../../ts/clients/accessLog/dto/AccessLogEntryDto"
  import Card from "../../common/form/Card.svelte"
  import SectionHeader from "../../common/form/SectionHeader.svelte"
  import AccessLogStringFilterBar from "../../common/filter/AccessLogStringFilterBar.svelte"
  import {LocationDto} from "../../../ts/clients/accessLog/dto/LocationDto"

  let filter: string = $state("")

  let logEntries: AccessLogEntryDto[] = $state([])

  const client = DI.accessLogEntriesWebSocketClient

  const dateTimeFormat = new Intl.DateTimeFormat(navigator.languages, { dateStyle: "short", timeStyle: "medium" })


  onMount(updateLogEntries)

  function updateLogEntries() {
    client.getLogEntriesContinuously(filter, (message) => {
      if (message.type == "Initial") {
        logEntries = message.entries
      } else {
        logEntries = [...message.entries, ...logEntries].sort((a, b) => b.timestamp.localeCompare(a.timestamp))
      }
    })
  }

  function filterChanged(newFilter: string) {
    filter = newFilter

    updateLogEntries()
  }

  function formatCityAndCountry(location: LocationDto | null): string {
    if (location == null) {
      return ""
    } else if (location.city != null) {
      const city = location.city + (location.subdivisionCode ? `, ${location.subdivisionCode}` : "")
      return `${city}, ${location.countryIsoCode}`
    } else {
      return `-, ${location.country}`
    }
  }

  function formatCityAndCountryTooltip(location: LocationDto | null): string {
    if (location == null) {
      return ""
    } else if (location.city != null) {
      const city = location.city + (location.subdivisionName ? `, ${location.subdivisionName}` : "")
      return `${city}, ${location.country}`
    } else {
      return `-, ${location.country}`
    }
  }

  function formatUpstream(entry: AccessLogEntryDto): string {
    if (entry.requestedDomain) {
      return entry.requestedDomain
    } else if (entry.upstream == null || entry.upstream.ingressNamespace == null || entry.upstream.serviceName == null) {
      return ""
    } else {
      return `${entry.upstream.ingressNamespace} / ${entry.upstream.serviceName}`
    }
  }

  function formatAutonomousSystem(entry: AccessLogEntryDto): string {
    if (entry.location?.autonomousSystem) {
      const as = entry.location!!.autonomousSystem
      const name = as.organization ?? as.name
      if (as.domain) {
        return `${as.domain} ${name}`
      } else {
        return name
      }
    } else {
      return ""
    }
  }

  function formatInstant(instant: string): string {
    const date = new Date(instant)

    return dateTimeFormat.format(date)
  }
</script>

<div class="w-full h-full flex-col">
  <div class="shrink-0">
    <AccessLogStringFilterBar {filterChanged} />
  </div>

  <Card classes="h-full mb-1">
    <div class="h-full flex-col p-2 lg:p-4">
      <SectionHeader title="Access Logs" />

      <div class="flex-1 w-full mt-2 grid grid-rows-[auto_1fr] text-sm">
        <div class="thead sticky top-0 z-[2]">
          <div class="h-9 grid grid-cols-[155px_115px_145px_145px_44px_56px_175px_minmax(0,1fr)_minmax(0,1fr)] font-bold text-zinc-500 bg-zinc-200 border-b border-zinc-500">
            <div class="flex items-center justify-center">Time</div>
            <div class="flex items-center justify-center">IP</div>
            <div class="flex items-center justify-center">Autonom. System</div>
            <div class="flex items-center justify-center">City / Country</div>
            <div class="flex items-center justify-center">Status</div>
            <div class="flex items-center justify-center">Meth.</div>
            <div class="flex items-center justify-center">Upstream</div>
            <div class="flex items-center justify-center">Path</div>
            <div class="flex items-center justify-center">User Agent</div>
          </div>
        </div>

        <!-- MainScreen applies a overall padding of p-2. Card has a bottom margin of mb-1. TabBar has a height of 40px. Between TabBar and Content is a margin of mt-2 lg:mt-3 -->
        <!-- Filter bar has a height of 62px. Below filter bar there is a margin of mb-3. -->
        <!-- The inner card div applies a padding of p-2 lg:p-4. SectionHeader has a height of 28px. Below SectionHeader is a margin of mt-2 mb-1. thead has a height of 36px. -->
        <div class="tbody max-h-[calc(100dvh-1rem-40px-0.75rem-62px-0.75rem-2rem-28px-0.5rem-2rem)] overflow-x-hidden overflow-y-auto">
          {#each logEntries as entry}
            <div class="min-h-9 grid grid-cols-[155px_115px_145px_145px_44px_56px_175px_minmax(0,1fr)_minmax(0,1fr)] border-t border-zinc-200 even:bg-zinc-100/50 hover:bg-zinc-200/50">
              <div class="flex items-center px-1">{ formatInstant(entry.timestamp) }</div>
              <div class="flex items-center px-1">{ entry.clientIpOrDomain }</div>
              <div class="flex items-center px-1 truncate" title={ formatAutonomousSystem(entry) }>{ formatAutonomousSystem(entry) }</div>
              <div class="flex items-center px-1 truncate" title={ formatCityAndCountryTooltip(entry.location) }>{ formatCityAndCountry(entry.location) }</div>
              <div class="flex items-center px-1">{ entry.responseStatusCode }</div>
              <div class="flex items-center px-1 truncate" title={ entry.httpMethod }>{ entry.httpMethod }</div>
              <div class="flex items-center px-1 truncate" title={ formatUpstream(entry) }>{ formatUpstream(entry) }</div>
              <div class="flex items-center px-1 truncate" title={ entry.requestedPath }>{ entry.requestedPath }</div>
              <div class="flex items-center px-1 truncate" title={ entry.userAgent }>{ entry.userAgent }</div>
            </div>
          {/each}
        </div>
      </div>
    </div>
  </Card>
</div>