(ns aoc.y2024.d06
  (:require
    [clojure.string :as str]
    [dom-top.core :refer [loopr]]))

(defn parse-input [input]
  (let [grid (->> input
                  str/split-lines
                  (mapv vec))]
    (loopr [guard nil
            obstacles #{}
            obstacles-by-row {}
            obstacles-by-col {}]
           [row (range (count grid))
            col (range (count (nth grid row)))]
           (case (get-in grid [row col])
             \^
             (recur {:dir :up :pos [row col]}
                    obstacles
                    obstacles-by-row
                    obstacles-by-col)

             \#
             (recur guard
                    (conj obstacles [row col])
                    (update obstacles-by-row row (fnil conj []) col)
                    (update obstacles-by-col col (fnil conj []) row))

             (recur guard
                    obstacles
                    obstacles-by-row
                    obstacles-by-col))
           {:guard guard
            :obstacles obstacles
            :obstacles-by-row (update-vals obstacles-by-row (comp (partial into []) sort))
            :obstacles-by-col (update-vals obstacles-by-col (comp (partial into []) sort))
            :height (count grid)
            :width (count (first grid))})))

(defmulti next-pos :dir)

(defmethod next-pos :up
  [{[row col] :pos}]
  [(dec row) col])

(defmethod next-pos :right
  [{[row col] :pos}]
  [row (inc col)])

(defmethod next-pos :down
  [{[row col] :pos}]
  [(inc row) col])

(defmethod next-pos :left
  [{[row col] :pos}]
  [row (dec col)])

(def rotate-right {:up :right
                   :right :down
                   :down :left
                   :left :up})

(defn move-guard [{:keys [guard obstacles]}]
  (let [guard' (update guard :dir #(cond-> % (obstacles (next-pos guard)) rotate-right))]
    (assoc guard' :pos (next-pos guard'))))

(defn on-board? [{{[row col] :pos} :guard :keys [height width]}]
  (and (< -1 row height)
       (< -1 col width)))

(defn step [state]
  (let [guard' (move-guard state)]
    (-> state
        (assoc :guard guard')
        (update :seen conj guard'))))

(defn part-1 [input]
  (let [state (parse-input input)
        state (assoc state :seen #{(:guard state)})]
    (->> state
         (iterate step)
         (drop-while on-board?)
         first
         :seen
         (map :pos)
         (into #{})
         count
         dec)))

(defn guard-loop? [state]
  (let [guard' (move-guard state)]
    (cond
      (not (on-board? {:guard guard' :height (:height state) :width (:width state)}))
      false

      ((:seen state) guard')
      true

      :else
      (recur (-> state
                 (assoc :guard guard')
                 (update :seen conj guard'))))))

(defn part-2 [input]
  (let [state (parse-input input)
        state (assoc state :seen #{})
        places (->> state
                    (iterate step)
                    (drop-while on-board?)
                    first
                    :seen
                    (filter #(on-board? {:guard % :height (:height state) :width (:width state)}))
                    (into #{}))
        obstacles (map (fn [{:keys [pos dir]}]
                         (case dir
                           :up
                           (update pos 0 dec)
                           :right
                           (update pos 1 inc)
                           :down
                           (update pos 0 inc)
                           :left
                           (update pos 1 dec)))
                       places)]
    (->> obstacles
         (remove #(= % (-> state :guard :pos)))
         (into #{})
         (filter #(guard-loop? (update state :obstacles conj %)))
         count)))
