(ns aoc.y2024.d12
  (:require
    [aoc.util :as u]
    [clojure.set :as set]))

(defn parse-input [input]
  (u/str->grid input))

(defn neighbors [pos]
  [(update pos 0 dec)
   (update pos 1 inc)
   (update pos 0 inc)
   (update pos 1 dec)])

(defn all-coords [grid]
  (for [row (range (u/grid-height grid))
        col (range (u/grid-width grid))]
    [row col]))

(defn new-plot [plant]
  {:plant plant
   :area 0
   :perimeter 0
   :cells #{}})

(defn step [{:keys [current-plot frontier grid remaining] :as state}]
  (let [current (first frontier)
        {new-frontier true out false} (->> current
                                           neighbors
                                           (group-by #(= (:plant current-plot) (get-in grid %))))
        {bordering true off-grid false} (group-by #(u/on-grid? grid %) out)
        frontier' (set/difference (set new-frontier) (:cells current-plot))
        frontier' (-> frontier (disj current) (set/union frontier'))
        current-plot (-> current-plot
                         (update :area inc)
                         (update :perimeter + (count bordering) (count off-grid))
                         (update :cells conj current))]
    (if (empty? frontier')
      (let [remaining' (set/difference remaining (:cells current-plot))
            current' (first remaining')
            current-plot' (when current' (new-plot (get-in grid current')))]
        (-> state
            (update :plots conj current-plot)
            (assoc :current-plot current-plot')
            (assoc :frontier (when current' #{current'}))
            (assoc :remaining remaining')))
      (-> state
          (assoc :current-plot current-plot)
          (assoc :frontier frontier')))))

(defn part-1 [input]
  (let [grid (parse-input input)
        state {:grid grid
               :current-plot (new-plot (get-in grid [0 0]))
               :remaining (-> grid all-coords set (disj [0 0]))
               :frontier #{[0 0]}
               :plots []}]
    (->> state
         (iterate step)
         (drop-while #(not (empty? (:remaining %))))
         first
         :plots
         (reduce (fn [acc {:keys [area perimeter]}]
                   (+ acc (* area perimeter)))
                 0))))

(defn get-left [pos dir]
  (case dir
    :up
    (update pos 1 dec)
    :right
    (update pos 0 dec)
    :down
    (update pos 1 inc)
    :left
    (update pos 0 inc)))

(defn get-forward [pos dir]
  (case dir
    :up
    (update pos 0 dec)
    :right
    (update pos 1 inc)
    :down
    (update pos 0 inc)
    :left
    (update pos 1 dec)))

(def turn-left {:up :left
                :right :up
                :down :right
                :left :down})

(def turn-right {:up :right
                 :right :down
                 :down :left
                 :left :up})

(defn walk-plot [grid {:keys [cells plant]}]
  (loop [pos (first (sort cells))
         dir :right
         sides 0
         seen? #{}]
    (if (seen? [pos dir])
      sides
      (let [left (get-left pos dir)
            forward (get-forward pos dir)]
        (cond
          (and (= plant (get-in grid forward))
               (not= plant (get-in grid left)))
          (recur forward dir sides (conj seen? [pos dir]))

          (= plant (get-in grid left))
          (recur (get-forward pos (turn-left dir)) (turn-left dir) (inc sides) (conj seen? [pos dir]))

          :else
          (recur pos (turn-right dir) (inc sides) (conj seen? [pos dir])))))))

(defn borders [{cells :cells}]
  (-> (into #{}
            (mapcat neighbors)
            cells)
      (set/difference cells)))

(defn part-2 [input]
  (let [grid (parse-input input)
        state {:grid grid
               :current-plot (new-plot (get-in grid [0 0]))
               :remaining (-> grid all-coords set (disj [0 0]))
               :frontier #{[0 0]}
               :plots []}
        plots (->> state
                   (iterate step)
                   (drop-while #(not (empty? (:remaining %))))
                   first
                   :plots
                   (map-indexed #(assoc %2 :id %1 :island-sides 0 :sides (walk-plot grid %2))))
        id->plot (reduce #(assoc %1 (:id %2) %2)
                         {}
                         plots)
        id->plot (reduce-kv (fn [m id plot]
                              (let [other-plots (vals (dissoc m id))
                                    plot-borders (borders plot)
                                    container (first (filter #(set/subset? plot-borders (:cells %)) other-plots))]
                                (if container
                                  (update-in m [(:id container) :island-sides] + (:sides plot))
                                  m)))
                            id->plot
                            id->plot)]
    (reduce (fn [acc {:keys [area island-sides sides]}]
              (+ acc (* area (+ island-sides sides))))
            0
            (vals id->plot))))

(comment
  (require 'hashp.core)
  (require '[aoc.util :as u])
  (let [in (u/input 2024 12 #_"p2.example2")]
    (part-2 in)
    #_(-> (part-1 in)
          (dissoc :grid)
          (dissoc :remaining))
    #_(parse-input in)))

;; 840320: too low
;; 876646: too high
;; 881330: too high
