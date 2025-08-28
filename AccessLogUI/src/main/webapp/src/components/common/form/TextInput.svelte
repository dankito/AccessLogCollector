<script lang="ts">
  let { label, value = $bindable(), placeholder = null, containerClasses = null, inputClasses = null, labelClasses = null, onInput = null, onChange = null }:
      { label: string; value: string, placeholder: string | null, containerClasses: string | null, inputClasses: string | null, labelClasses: string | null,
        onInput: ((value: string) => void) | null, onChange: ((value: string) => void) | null } = $props()

  function oninput(event: Event) {
      value = valueFromEvent(event)

      if (onInput) {
        onInput(value)
      }
  }

  function onchange(event: Event) {
    const value = valueFromEvent(event)

    if (onChange) {
      onChange(value)
    }
  }

  function valueFromEvent(event: Event) {
    const target = event.target as HTMLInputElement

    return target.value
  }
</script>


<div class={[ "flex items-center my-1", containerClasses ]}>
  <label for={`textInputFor_${label}`} class="max-sm:mr-1 mr-2 { labelClasses ?? '' }">{ label }</label>

  <input type="text" id={`textInputFor_${label}`} value={value} placeholder={ placeholder ?? '' } {oninput} {onchange}
         class={[ "p-2 md:px-3 border rounded focus:outline-none focus:border-highlight transition-colors", inputClasses ?? "" ]}>
</div>
