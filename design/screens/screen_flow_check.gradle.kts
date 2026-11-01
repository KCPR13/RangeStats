tasks.register("screenFlowCheck") {
    group = "verification"
    description = "Validates the flow data embedded in design/screens/screen_flow.html against the HTML screen files."

    val screensDir = layout.projectDirectory.dir("design/screens").asFile

    doLast {
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        val slurper = groovy.json.JsonSlurper()

        val flowHtml = java.io.File(screensDir, "screen_flow.html")
        if (!flowHtml.isFile) throw GradleException("screenFlowCheck: missing ${flowHtml.path}")
        val embeddedMatch =
            Regex("""<script type="application/json" id="flow-data">(.*?)</script>""", RegexOption.DOT_MATCHES_ALL)
                .find(flowHtml.readText(Charsets.UTF_8))
                ?: throw GradleException("screenFlowCheck: screen_flow.html has no embedded <script id=\"flow-data\">")

        @Suppress("UNCHECKED_CAST")
        val data =
            try {
                slurper.parseText(embeddedMatch.groupValues[1]) as Map<String, Any?>
            } catch (e: Exception) {
                throw GradleException("screenFlowCheck: embedded flow-data in screen_flow.html is not valid JSON: ${e.message}")
            }

        @Suppress("UNCHECKED_CAST")
        val screens = (data["screens"] as? List<Map<String, Any?>>).orEmpty()

        @Suppress("UNCHECKED_CAST")
        val transitions = (data["transitions"] as? List<Map<String, Any?>>).orEmpty()
        val start = data["start"] as? String

        val ids = screens.map { it["id"] as? String ?: "" }
        val byId = screens.associateBy { it["id"] as? String ?: "" }

        ids.groupingBy { it }.eachCount().filter { it.value > 1 }.keys.forEach { errors += "duplicate screen id: $it" }

        val allowedRoot = setOf("screen_flow.html", "screen_flow_check.gradle.kts")
        screensDir.listFiles().orEmpty().filter { it.isFile && it.name !in allowedRoot }.forEach {
            errors += "stray file directly in design/screens/: ${it.name}"
        }

        val htmlOnDisk =
            screensDir
                .listFiles()
                .orEmpty()
                .filter { it.isDirectory }
                .flatMap { dir -> dir.listFiles().orEmpty().filter { it.isFile && it.name.endsWith(".html") }.map { "${dir.name}/${it.name}" } }
                .toSet()
        val filesInJson = screens.map { it["file"] as? String ?: "" }.toSet()

        (htmlOnDisk - filesInJson).sorted().forEach { errors += "HTML without a node in screen_flow.html: $it" }
        screens.forEach { s ->
            val id = s["id"] as? String ?: "?"
            val file = s["file"] as? String
            val module = s["module"] as? String
            if (file == null || module == null) {
                errors += "node '$id' lacks file or module"
                return@forEach
            }
            if (!java.io.File(screensDir, file).isFile) errors += "node '$id': file does not exist: $file"
            if (file.substringBefore('/') != module) errors += "node '$id': module '$module' does not match folder of $file"
            if (file.removeSuffix(".html").substringAfterLast('/') != id) errors += "node '$id': id does not match file name $file"
            val stateOf = s["stateOf"] as? String
            if (stateOf != null) {
                val target = byId[stateOf]
                if (target == null) errors += "node '$id': stateOf '$stateOf' does not exist"
                else if (target["stateOf"] != null) errors += "node '$id': stateOf '$stateOf' points to a non-primary node"
            }
        }
        if (start == null || start !in byId) errors += "start '$start' does not exist"

        transitions.forEach { t ->
            val from = t["from"] as? String
            val to = t["to"] as? String
            if (from !in byId) errors += "transition from unknown node '$from' (to '$to')"
            if (to !in byId) errors += "transition to unknown node '$to' (from '$from')"
            if (t["source"] != "both") {
                warnings += "discrepancy: $from -> $to [${t["trigger"]}] source=${t["source"]}"
            }
        }

        if (errors.isEmpty()) {
            fun primaryOf(id: String) = (byId[id]?.get("stateOf") as? String) ?: id
            val adjacency = HashMap<String, MutableSet<String>>()
            transitions.forEach { t ->
                adjacency.getOrPut(primaryOf(t["from"] as String)) { mutableSetOf() }.add(primaryOf(t["to"] as String))
            }
            val reached = mutableSetOf<String>()
            val queue = ArrayDeque<String>()
            queue.add(start!!)
            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                if (reached.add(cur)) queue.addAll(adjacency[cur].orEmpty())
            }
            screens.forEach { s ->
                val id = s["id"] as String
                val primary = (s["stateOf"] as? String) ?: id
                if (primary !in reached) warnings += "unreachable from start: $id"
            }
        }

        println("screenFlowCheck")
        println("  screens: ${screens.size}, transitions: ${transitions.size}, HTML files: ${htmlOnDisk.size}")
        warnings.forEach { println("  WARN  $it") }
        errors.forEach { println("  ERROR $it") }
        println("  summary: ${errors.size} error(s), ${warnings.size} warning(s)")
        if (errors.isNotEmpty()) throw GradleException("screenFlowCheck failed with ${errors.size} error(s)")
    }
}
