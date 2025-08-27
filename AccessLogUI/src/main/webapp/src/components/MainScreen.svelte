<script lang="ts">
  import AccessLogsListTab from "./tabs/accessLogsList/AccessLogsListTab.svelte"
  import StatisticsTab from "./tabs/statistics/StatisticsTab.svelte"
  import TabBar from "./common/controls/TabBar.svelte"

  let selectedTab: string = $state("Access Logs")
</script>


<div class="w-full h-full p-2 flex flex-col">
  <div class="sticky top-0 z-10">
    <TabBar tabs={[ "Access Logs", "Statistics" ]} {selectedTab} selectionChanged={tab => selectedTab = tab} />
  </div>

  <div class="flex-1 flex mt-2 lg:mt-3 overflow-hidden">
    <div class={[ "w-full h-full", selectedTab === "Access Logs" ? "" : "hidden" ]}>
      <AccessLogsListTab />
    </div>
    <div class={[ "w-full h-full", selectedTab === "Statistics" ? "" : "hidden" ]}>
      <StatisticsTab />
    </div>
  </div>
</div>