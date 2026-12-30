"""Validate the versioned GuitarLab lesson bundle before packaging."""
from graphlib import CycleError, TopologicalSorter
import json
import sys
from pathlib import Path


def validate(bundle):
    if bundle.get("version") != 2:
        raise ValueError("Unsupported content version")
    lessons = bundle.get("lessons")
    if not isinstance(lessons, list) or not lessons:
        raise ValueError("Expected at least one lesson")
    graph = {}
    for lesson in lessons:
        for key in ("id", "title", "body", "question", "hint", "objective"):
            if not isinstance(lesson.get(key), str) or not lesson[key].strip():
                raise ValueError(f"Missing lesson field {key}")
        lesson_id = lesson["id"]
        if lesson_id in graph:
            raise ValueError(f"Duplicate lesson ID {lesson_id}")
        prerequisites = lesson.get("prerequisites")
        if (not isinstance(prerequisites, list)
                or any(not isinstance(key, str) or not key for key in prerequisites)
                or len(prerequisites) != len(set(prerequisites))):
            raise ValueError(f"Invalid prerequisites in {lesson_id}")
        graph[lesson_id] = prerequisites
        minutes = lesson.get("estimatedMinutes")
        if type(minutes) is not int or minutes < 1:
            raise ValueError(f"Invalid duration in {lesson_id}")
        choices = lesson.get("choices")
        if (not isinstance(choices, list) or len(choices) < 2
                or any(not isinstance(item, str) or not item.strip() for item in choices)
                or len(set(choices)) != len(choices)):
            raise ValueError(f"Invalid choices in {lesson_id}")
        answer = lesson.get("answer")
        if type(answer) is not int or not 0 <= answer < len(choices):
            raise ValueError(f"Invalid answer in {lesson_id}")
    for lesson_id, prerequisites in graph.items():
        if missing := set(prerequisites).difference(graph):
            raise ValueError(f"Missing prerequisite in {lesson_id}: {missing}")
    try:
        tuple(TopologicalSorter(graph).static_order())
    except CycleError as error:
        raise ValueError(f"Circular prerequisites: {error.args[1]}") from error
    return len(graph)


def structure(bundle):
    return [(lesson["id"], set(lesson["prerequisites"]), lesson["estimatedMinutes"],
             len(lesson["choices"]), lesson["answer"]) for lesson in bundle["lessons"]]


if __name__ == "__main__":
    default = Path(__file__).resolve().parents[1] / "composeApp/src/androidMain/assets/lessons.v2.json"
    paths = [Path(arg) for arg in sys.argv[1:]] or [default, default.with_name("lessons.en.v2.json")]
    expected = None
    for path in paths:
        bundle = json.loads(path.read_text(encoding="utf-8"))
        count = validate(bundle)
        ids = structure(bundle)
        if expected is not None and ids != expected:
            raise ValueError(f"Lesson structure differs in {path.name}")
        expected = ids
        print(f"{path.name}: {count} valid lessons")
