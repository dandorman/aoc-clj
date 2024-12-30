(ns aoc.y2024.d20
  (:require
    [aoc.util :as u]
    [dom-top.core :refer [loopr]]))

(defn grid-index-of [pred grid]
  (loopr []
         [row (range (u/grid-height grid))
          col (range (u/grid-width grid))]
         (let [pos [row col]]
           (if (pred (get-in grid pos))
             pos
             (recur)))))

(defn mover [idx op]
  (fn move
   ([pos]
    (move pos 1))
   ([pos dist]
    (update pos idx op dist))))

(def up (mover 0 -))
(def right (mover 1 +))
(def down (mover 0 +))
(def left (mover 1 -))

(def neighbors (juxt up right down left))

(defn parse-input [input]
  (let [grid (u/str->grid input)]
    {:grid grid
     :start (grid-index-of #(= % \S) grid)
     :end (grid-index-of #(= % \E) grid)}))

(defn next-location [{:keys [grid steps-to location]}]
  (->> location
       neighbors
       (filter (fn [pos]
                 (and (#{\. \E} (get-in grid pos))
                      (not (contains? steps-to pos)))))
       first))

(defn cheater [dir]
  (fn [grid location]
    (let [neighbor (dir location)]
      (when (= \# (get-in grid neighbor))
        (let [cheat (dir location 2)]
          (when (#{\. \E} (get-in grid cheat))
            cheat))))))

(def cheat-up (cheater up))
(def cheat-right (cheater right))
(def cheat-down (cheater down))
(def cheat-left (cheater left))

(def cheats (juxt cheat-up cheat-right cheat-down cheat-left))

(defn cheat-for [{:keys [grid location steps-to]}]
  (->> location
       (cheats grid)
       (keep #(when-not (contains? steps-to %) %))
       (into #{})))

(defn step [{:keys [grid location steps] :as state}]
  (if (= \E (get-in grid location))
    (-> state
        (assoc-in [:steps-to location] steps)
        (assoc :at-end? true))
    (let [location' (next-location state)
          cheats' (cheat-for state)]
      (-> state
          (assoc :location location')
          (assoc-in [:steps-to location] steps)
          (cond-> (seq cheats') (assoc-in [:cheats location] cheats'))
          (update :steps inc)))))

(defn solve-maze [state]
  (let [state (merge state {:steps-to {}
                            :cheats {}
                            :steps 0
                            :location (:start state)})]
    (->> state
         (iterate step)
         (drop-while (complement :at-end?))
         first)))

(defn time-saved [results]
  (mapcat (fn [[start ends]]
            (let [steps-to-pos (get-in results [:steps-to start])]
              (map #(- (get-in results [:steps-to %]) steps-to-pos 2) ends)))
          (:cheats results)))

(defn part-1 [input]
  (let [results (->> input
                     parse-input
                     solve-maze)]
    (->> results
         time-saved
         (filter #(<= 100 %))
         count)))

(defn simple-step [{:keys [grid location steps] :as state}]
  (if (= \E (get-in grid location))
    (-> state
        (assoc-in [:steps-to location] steps)
        (assoc :at-end? true))
    (let [location' (next-location state)]
      (-> state
          (assoc :location location')
          (assoc-in [:steps-to location] steps)
          (assoc-in [:next-step location] location')
          (update :steps inc)))))

(defn walk-maze [state]
  (-> state
      (merge {:steps-to {}
              :steps 0
              :next-step {}
              :location (:start state)})
      (->> (iterate simple-step)
           (drop-while (complement :at-end?))
           first)))

(defn time-saved-2 [{[row col :as location] :location :keys [shortcut-distance steps-to]}]
  (keep (fn [[target-row target-col :as target]]
          (let [manhattan-distance (+ (abs (- target-row row)) (abs (- target-col col)))]
            (when (<= manhattan-distance shortcut-distance)
              (let [path-distance (- (steps-to target) (steps-to location))]
                (when (< manhattan-distance path-distance)
                  (- path-distance manhattan-distance))))))
        (-> steps-to (dissoc location) keys)))

(defn gather-shortcuts-step [{:keys [end location next-step] :as state}]
  (-> state
      (update :time-saved into (time-saved-2 state))
      (cond-> (= end location) (assoc :at-end? true) :else (update :location next-step))))

(defn gather-shortcuts [state]
  (-> state
      walk-maze
      (merge {:location (:start state)
              :shortcut-distance 20
              :time-saved []})
      (dissoc :at-end?)
      (->> (iterate gather-shortcuts-step)
           (drop-while (complement :at-end?))
           first)))

(defn part-2 [input]
  (->> input
       parse-input
       gather-shortcuts
       :time-saved
       (filter #(<= 100 %))
       count))
