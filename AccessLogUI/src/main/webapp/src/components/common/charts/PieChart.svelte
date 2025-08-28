<script lang="ts">
  import ApexCharts from "apexcharts"
  import {onMount, tick} from "svelte"
  import {PieChartSegment} from "./PieChartSegment"

  let { segments, title = null, classes = null, height = "450px", width = "350px" }:
    { segments: PieChartSegment[], title: string | null, classes: string | null, height: string | number, width: string | number } = $props()

  let chartElement: HTMLDivElement
  let chart: ApexCharts

  onMount(async () => {
    await tick() // wait for DOM to settle and to now block main thread for heavy weight chart.render()

    chart = await createChart()
  })

  $effect(() => {
    if (segments.length && chart) { // it's important to state segments first, otherwise effect will not run
      chart.updateOptions({
        labels: segments.map(segment => segment.label),
        series: segments.map(segment => segment.percentage),
      }, true, true)
    }
  })

  async function createChart(): Promise<ApexCharts> {
    const chart = new ApexCharts(chartElement, {
      chart: {
        type: "pie",
        height: height,
        // width: width
      },
      labels: segments.map(segment => segment.label),
      series: segments.map(segment => segment.percentage),
      legend: { position: "bottom" },
    })

    await chart.render()

    return chart
  }
</script>

<div class={[ "flex flex-col items-center flex-[1_1_100%] md:flex-[1_1_600px] m-w-full md:m-w-[600px]", classes ]}>
  {#if title}
    <div class="flex justify-center text-zinc-500 font-bold mb-1">{ title }</div>
  {/if}

  <div bind:this={chartElement}></div>
</div>