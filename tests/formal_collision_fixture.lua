-- Two opposite trips reuse a token across a reload, with the newer trip already committed.
local function ticket(sourceId, targetId, origin, target, created, receipt, phase)
    return {
        token = "SQPT-8", sourceId = sourceId, targetId = targetId,
        playerKey = "SQPPLAYER-1", playerNum = 0, origin = origin, target = target,
        created = created, cost = 0.5, receipt = receipt, phase = phase,
        clientFlags = { ghost = false, noClip = false, blockMovement = false }
    }
end
local left = { id = "SQP-1", name = "West", pairId = "SQP-2", x = 100, y = 200, z = 0,
    facing = 0, schema = 3, removed = false }
local right = { id = "SQP-2", name = "East", pairId = "SQP-1", x = 300, y = 400, z = 1,
    facing = 0, schema = 3, removed = false }
local recent = ticket(left.id, right.id, { x = 100.5, y = 201.5, z = 0 }, right, 81,
    { { slot = 1, itemId = 101, before = 0.375, after = 0 },
      { slot = 4, itemId = 104, before = 0.875, after = 0.75 } }, "committed")
recent.reason, recent.sourceSettled = "arrived", false
local older = ticket(right.id, left.id, { x = 301.5, y = 401.5, z = 1 }, left, 80,
    { { slot = 1, itemId = 201, before = 1, after = 0.5 } }, "debited")
FORMAL_COLLISION = {
    newer = recent,
    doors = {
        [left.id] = { ticket = recent, slots = { 101, 102, 103, 104 } },
        [right.id] = { ticket = older, slots = { 201, 202, 203, 204 } }
    }
}
