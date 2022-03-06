(ns aoc.y2020.d12.part-1)

(defmulti process-command (fn [cmd & _] cmd))

(defmethod process-command "N"
  [_ amt state]
  (update-in state [:pos 1] + amt))

(defmethod process-command "S"
  [_ amt state]
  (update-in state [:pos 1] - amt))

(defmethod process-command "E"
  [_ amt state]
  (update-in state [:pos 0] + amt))

(defmethod process-command "W"
  [_ amt state]
  (update-in state [:pos 0] - amt))

(defmethod process-command "L"
  [_ amt {:keys [facing] :as state}]
  (let [turns (/ amt 90)
        dirs (drop-while (complement #{facing}) (cycle ["E" "N" "W" "S"]))
        new-facing (first (drop turns dirs))]
    (assoc state :facing new-facing)))

(defmethod process-command "R"
  [_ amt {:keys [facing] :as state}]
  (let [turns (/ amt 90)
        dirs (drop-while (complement #{facing}) (cycle ["E" "S" "W" "N"]))
        new-facing (first (drop turns dirs))]
    (assoc state :facing new-facing)))

(defmethod process-command "F"
  [_ amt state]
  (process-command (:facing state) amt state))
