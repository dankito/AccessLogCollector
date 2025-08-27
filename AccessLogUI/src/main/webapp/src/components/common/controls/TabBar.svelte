<script lang="ts">
  let { tabs, selectedTab = null, selectionChanged }: { tabs: string[], selectedTab: string | null, selectionChanged: (tab: string) => void } = $props()

  function selectedTabChanged(tab: string) {
      selectedTab = tab

      selectionChanged(tab)
  }
</script>


<div class="h-[40px] flex justify-evenly bg-white shadow-md">
  {#each tabs as tab}
    <button class={[ "w-full mx-1 md:mx-8 lg:mx-12 xl:mx-20 py-2 font-medium truncate transition-colors duration-200",
              selectedTab === tab ? "border-b-2 border-highlight text-highlight" : "mb-0.5 text-gray-500" ]}
      onclick={() => selectedTabChanged(tab)} >
      { tab }
    </button>
  {/each}
</div>