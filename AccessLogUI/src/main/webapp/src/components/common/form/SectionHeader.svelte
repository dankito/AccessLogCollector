<script lang="ts">
  let { title, addTopMargin = false }: { title: string, addTopMargin: boolean } = $props()
</script>


<div class="text-zinc-500 text-lg font-bold { addTopMargin ? 'mt-4' : '' }">{ title }</div>
