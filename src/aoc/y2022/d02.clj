(ns aoc.y2022.d02
  (:require
    [clojure.set :as set]
    [clojure.string :as str]))

(def shape-score {:rock 1 :paper 2 :scissors 3})

(def shapes
  (->> (take 3 (partition 3 1 (cycle [:rock :paper :scissors])))
       (reduce (fn [m [shape win lose]]
                 (assoc m shape {:lose lose
                                 :draw shape
                                 :win win}))
               {})))

(def scores
  (-> (reduce-kv (fn [m shape {:keys [lose draw win]}]
                   (merge m
                          (-> {[shape lose] (+ 0 (shape-score lose))
                               [shape draw] (+ 3 (shape-score draw))
                               [shape win] (+ 6 (shape-score win))})))
                 {}
                 shapes)))

(def opponent->letter {:rock \A :paper \B :scissors \C})

(def self->letter {:rock \X :paper \Y :scissors \Z})

(defn part [play->score input]
  (->> input
       str/split-lines
       (transduce (map play->score) +)))

(def part-1-play->scores
  (update-keys scores (fn [[opponent self]]
                        (str (opponent->letter opponent)
                             \space
                             (self->letter self)))))

(def part-1 (partial part part-1-play->scores))

(def strategy->code {:lose \X, :draw \Y, :win \Z})

(def part-2-play->score
  (let [shapes' (update-vals shapes set/map-invert)]
    (update-keys scores (fn [[opponent _ :as play]]
                          (str (opponent->letter opponent)
                               \space
                               (strategy->code (get-in shapes' play)))))))

(def part-2 (partial part part-2-play->score))
