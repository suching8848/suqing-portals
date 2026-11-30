local T, World = TEST, SuQingPortals.World
local check, near = T.assert, T.near
local fixture = FORMAL_COLLISION
local database = ModData.getOrCreate(World.STORE_KEY)
SandboxVars = { SuQingPortals = { TransferCost = 0.5 } }

local function copy(value)
    if type(value) ~= "table" then return value end
    local result = {}
    for key, entry in pairs(value) do result[key] = copy(entry) end
    return result
end

local function makeDoor(id, x, y, z)
    local square = T.square(x, y, z, false)
    local object = T.object(square)
    object.data.SuQingPortals = { schema = 1, id = id, facing = 0, slots = {} }
    local record = World.register(object)
    check(record and record.id == id, "known door registered")
    return object, square
end

local left, leftSquare = makeDoor("SQP-1", 100, 200, 0)
local right, rightSquare = makeDoor("SQP-2", 300, 400, 1)
local operator = T.player(leftSquare, 0)
operator.data.SuQingPortalsPlayerId = fixture.newer.playerKey
check(World.Pair(operator, left, "SQP-2"), "doors paired for recovery fixture")

local function putBatteries(object, square, row, ownTicket)
    operator.square = square
    local batteries = {}
    local initial = {}
    for _, receipt in ipairs(ownTicket.receipt) do initial[receipt.slot] = receipt.before end
    for index = 1, 4 do
        local battery = T.battery(initial[index] or 1)
        battery.id = row.slots[index]
        operator.inventory:AddItem(battery)
        check(World.Install(operator, object, battery, index), "saved battery ID in same physical slot")
        batteries[index] = battery
    end
    return batteries
end

local oldRow, latestRow = fixture.doors["SQP-2"], fixture.doors["SQP-1"]
local oldTicket, latestTicket = oldRow.ticket, latestRow.ticket
local rightItems = putBatteries(right, rightSquare, oldRow, oldTicket)
local leftItems = putBatteries(left, leftSquare, latestRow, latestTicket)
local leftData, rightData = left.data.SuQingPortals, right.data.SuQingPortals

local function lock(data, ticket)
    data.pendingToken, data.pendingTransfer = ticket.token, copy(ticket)
end

lock(leftData, latestTicket)
lock(rightData, oldTicket)
rightData.recoveryError = "battery_changed"
database.completed[oldTicket.token] = copy(fixture.newer)
local collided = database.completed[oldTicket.token]
rightItems[1].charge = oldTicket.receipt[1].after
local staleCharge = rightItems[1].charge

local blocked = copy(collided)
blocked.created = oldTicket.created - 1
database.completed[oldTicket.token] = blocked
check(World.register(right) and rightData.pendingToken == oldTicket.token, "older conflicting completion stays blocked")
check(World.State(right).reason == "transfer_record_conflict", "conflict is visible in the UI")
near(rightItems[1].charge, staleCharge, "conflict cannot modify current charge")

database.completed[oldTicket.token] = collided
database.pending["another"] = { playerKey = oldTicket.playerKey }
check(World.register(right) and rightData.pendingToken == oldTicket.token, "active reservation blocks stale-lock cleanup")
database.pending["another"] = nil
check(World.register(right) and rightData.pendingToken == nil and rightData.pendingTransfer == nil,
    "exact SQP-2 collision unlocks after its later opposite completed trip")
check(rightData.recoveryError == nil and World.State(right).canTeleport, "SQP-2 can teleport again")
near(rightItems[1].charge, staleCharge, "unlock leaves SQP-2 battery as held")
check(database.completed[oldTicket.token] == collided and not collided.sourceSettled, "SQP-1 receipt never settled against SQP-2")
check(World.register(right) and rightData.pendingToken == nil, "repeat load is idempotent")
check(World.register(left) and leftData.pendingToken == nil and collided.sourceSettled,
    "own late completion still settles against the correct source")
for _, entry in ipairs(latestTicket.receipt) do near(leftItems[entry.slot].charge, entry.after, "SQP-1 settles exactly its original receipt") end

operator.square = rightSquare
database.nextTransfer = 8
local fresh = World.BeginTransfer(operator, right)
check(fresh and fresh.token:match("^SQPT%-%x+%-") and fresh.token ~= oldTicket.token,
    "new transfer uses independent UUID despite stale sequence")
local foreign = copy(fresh)
foreign.sourceId, foreign.targetId = fresh.targetId, fresh.sourceId
lock(rightData, foreign)
local paid = rightItems[1].charge
local ok, failure = World.FinishTransfer(operator, fresh.token, false, "arrived_at_source")
check(not ok and failure == "transfer_record_conflict", "finalization rejects different route under same token")
near(rightItems[1].charge, paid, "failed finalization leaves paid battery unchanged")
check(rightData.pendingToken == fresh.token, "actual source lock was not cleared")

operator.data.SuQingPortalsPending = { token = fresh.token, sourceId = foreign.sourceId, targetId = foreign.targetId }
local pending, pendingError = World.getPending(operator)
check(pending == nil and pendingError == "transfer_record_conflict", "stale player marker cannot select the other trip")
local recovered, recoverError = World.recoverPlayer(operator, "returned")
check(not recovered and recoverError == "transfer_record_conflict", "stale player marker does not initiate recovery")
operator.data.SuQingPortalsPending = { token = fresh.token, sourceId = fresh.sourceId, targetId = fresh.targetId }
lock(rightData, fresh)
check(World.FinishTransfer(operator, fresh.token, false, "returned"), "the actual ticket still refunds exactly once")
near(rightItems[1].charge, staleCharge, "verified refund restores pre-transfer charge")

database.nextTransfer = 8
local nextTrip = World.BeginTransfer(operator, right)
check(nextTrip and nextTrip.token ~= fresh.token and nextTrip.token ~= oldTicket.token,
    "new ticket is distinct after reusing stale sequence")

print("PORTAL JOURNAL REGRESSION PASS checks=" .. tostring(T.checks))

