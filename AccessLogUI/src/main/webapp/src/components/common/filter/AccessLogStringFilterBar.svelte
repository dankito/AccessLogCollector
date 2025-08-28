<script lang="ts">
  import Card from "../form/Card.svelte"
  import TextInput from "../form/TextInput.svelte"

  let { filterChanged }: { filterChanged: ((filter: string) => void) | null } = $props()

  let filter: string = $state("")

  function onChange() {
    if (filterChanged) {
      filterChanged(filter)
    }
  }
</script>


<Card classes="w-full mb-3 p-1.5">
  <TextInput label="Filter" bind:value={filter} {onChange} placeholder="city=New York; country!=DE; ip!=1.2.3.4"
             containerClasses="w-full" labelClasses="shrink-0" inputClasses="w-full" />
</Card>