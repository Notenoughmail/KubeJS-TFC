StartupEvents.registry('block', e => {
    e.create('anvil', 'tfc:anvil')
        .tier(9)
        .texture('tfc:block/metal/smooth/gold');

    e.create('rock_anvil', 'tfc:anvil')
        .tier(0)
        .rockAnvil()
        .itemHeight(1)
})
