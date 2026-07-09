package com.wencheng.keeperhubstarter.model;

import java.time.OffsetDateTime;
import java.util.List;

public record HackathonProfile(
        String name,
        String dorahacksUrl,
        String prize,
        String bountyTarget,
        OffsetDateTime submissionOpenAt,
        OffsetDateTime deadlineAt,
        OffsetDateTime winnersAt,
        List<String> requirements,
        List<String> judgingSignals
) {

    public static HackathonProfile keeperHub() {
        return new HackathonProfile(
                "KeeperHub - Agents Onchain Hackathon",
                "https://dorahacks.io/hackathon/agents-onchain/detail",
                "$5,000 total: 1st $2,000, 2nd $1,200, 3rd $800, plus $1,000 onboarding bounty",
                "Best Onboarding UX Improvement",
                OffsetDateTime.parse("2026-07-27T05:01:00+08:00"),
                OffsetDateTime.parse("2026-08-13T10:00:00+08:00"),
                OffsetDateTime.parse("2026-08-20T00:00:00Z"),
                List.of(
                        "GitHub/GitLab/Bitbucket source code link",
                        "Short demo video",
                        "A working agent that executes onchain through KeeperHub",
                        "A transaction link produced by the agent via KeeperHub",
                        "Clear setup notes for new builders"
                ),
                List.of(
                        "Working onchain execution beats a polished mockup",
                        "Use KeeperHub surfaces such as MCP, CLI, workflow builder, or audit trail",
                        "Show reliability: status polling, retries, logs, gas/error visibility",
                        "Improve the zero-to-first-transaction developer experience"
                )
        );
    }
}
