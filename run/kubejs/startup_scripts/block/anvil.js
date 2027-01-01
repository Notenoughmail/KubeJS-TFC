StartupEvents.registry('block', e => {
    e.create('anvil', 'tfc:anvil')
        .tier(9)
        .defaultName(Text.literal('Neat!'))
        .itemHeight(11 / 12)
        .textureAll('tfc:block/metal/smooth/gold');
})
