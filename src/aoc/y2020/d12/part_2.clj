(ns aoc.y2020.d12.part-2)

(defmulti process-command (fn [cmd & _] cmd))

(defmethod process-command "N"
  [_ amt state]
  (update-in state [:waypoint 1] + amt))

(defmethod process-command "S"
  [_ amt state]
  (update-in state [:waypoint 1] - amt))

(defmethod process-command "E"
  [_ amt state]
  (update-in state [:waypoint 0] + amt))

(defmethod process-command "W"
  [_ amt state]
  (update-in state [:waypoint 0] - amt))

(defmethod process-command "L"
  [_ amt {:keys [waypoint] :as state}]
  (let [turns (/ amt 90)]
    (assoc state :waypoint (reduce (fn [[x y] _] [(- y) x]) waypoint (range turns)))))

(defmethod process-command "R"
  [_ amt {:keys [waypoint] :as state}]
  (let [turns (/ amt 90)]
    (assoc state :waypoint (reduce (fn [[x y] _] [y (- x)]) waypoint (range turns)))))

(defmethod process-command "F"
  [_ amt {[dx dy] :waypoint [x y] :pos :as state}]
  (assoc state :pos [(+ x (* amt dx)) (+ y (* amt dy))]))
