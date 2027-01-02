TFCEvents.data(e => {
    e.fauna(f => {
        f.temperature(-10, 15)
        f.groundwater(0, 500)
        f.forest(0, 4)
        f.fuzzy()
        f.solid()
    }, 'minecraft:cow');
})

ServerEvents.registry('neoforge:biome_modifier', e => {
    e.create('fauna_cow', 'add_spawns')
        .biomes(/tfc:.+/)
        .spawns([{
            entityType: 'minecraft:cow',
            minCount: 5,
            maxCount: 10,
            weight: 30
        }])
})