local tt = require('tiertagger')

return {
    ["base_url"] = "https://mctiers.net/api/v2",
    ['gamemodes'] = function()
        local res = tt.fetch('/mode/list')
        local modes = tt.parse_json(res)
        local table = {}
        local i = 1
        for k, v in pairs(modes) do
            table[i] = { ["id"] = k, ["title"] = v["title"] }
            i = i + 1
        end
        return table
    end,
    ['player'] = function(uuid)
        local res = tt.fetch('/profile/' .. uuid)
        return tt.parse_json(res)
    end,
    ["search"] = function(name)
        local res = tt.fetch('/profile/by-name/' .. name)
        return tt.parse_json(res)
    end
}